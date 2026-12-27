package com.dctimer.glow;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.*;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import com.dctimer.APP;
import com.dctimer.R;
import com.dctimer.util.Utils;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import static com.dctimer.glow.GlowPresetZip.*;

/** SAF transport and import confirmation. No database, BLE or session preferences are passed to the codec. */
public final class GlowPresetTransfer {
    private static final int IMPORT=2470, EXPORT=2471;
    public static final String ICON_GROUP="glow_local_icon_group";
    private static final String FOLDER="glow-imports";
    private final Activity activity;
    private final SharedPreferences sp;
    private final Runnable refresh;
    private AlertDialog dialog;
    private ProgressDialog progress;
    private Thread worker;
    private boolean closed;
    private File pending;

    public GlowPresetTransfer(Activity a,SharedPreferences prefs,Runnable onApply) {
        activity=a; sp=prefs; refresh=onApply;
    }
    static File iconFile(Context c,String group) {
        return new File(new File(new File(c.getFilesDir(),FOLDER),group),ICON);
    }
    private String str(int id) { return activity.getString(id); }
    private void message(int id) { Toast.makeText(activity,id,Toast.LENGTH_LONG).show(); }
    public void open(boolean exporting) {
        if (worker!=null || closed) return;
        if (Build.VERSION.SDK_INT<19) { message(R.string.gp_picker); return; }
        if (!exporting) {
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
            i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/zip","application/x-zip-compressed","application/octet-stream"});
            launch(i,IMPORT); return;
        }
        LinearLayout body=new LinearLayout(activity); body.setOrientation(LinearLayout.VERTICAL);
        int pad=Math.round(activity.getResources().getDisplayMetrics().density*22);
        body.setPadding(pad,pad/2,pad,0);
        TextView hint=new TextView(activity); hint.setText(str(R.string.gp_share));body.addView(hint);
        CheckBox bg=new CheckBox(activity),ic=new CheckBox(activity);
        int kind=GlowTheme.bgKind;
        if (kind==1 || kind==2) {
            bg.setText(kind==1?R.string.gp_image:R.string.gp_video);
            bg.setChecked(!APP.useBgcolor);body.addView(bg);
        }
        if (GlowTheme.customIcon) { ic.setText(R.string.gp_icon); ic.setChecked(true); body.addView(ic); }
        ScrollView scroll=new ScrollView(activity); scroll.addView(body);
        dialog=new com.dctimer.activity.GlassDialogBuilder(activity).setTitle(R.string.gp_export).setView(scroll)
                .setNegativeButton(R.string.btn_cancel,null).setPositiveButton(R.string.gp_save,(d,w)->{
                    Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip");
                    String stamp=new SimpleDateFormat("yyyyMMdd-HHmmss",Locale.US).format(new Date());
                    i.putExtra(Intent.EXTRA_TITLE,"DCTimer-Glow-"+stamp+".zip");
                    launch(i,EXPORT+(bg.isChecked()?1:0)+(ic.isChecked()?2:0));
                }).show();
    }
    private void launch(Intent i,int id) {
        try { activity.startActivityForResult(i,id); }
        catch (ActivityNotFoundException | SecurityException ex) { message(R.string.gp_picker); }
    }
    public boolean result(int request,int result,Intent data) {
        if (request<IMPORT || request>EXPORT+3) return false;
        if (result!=Activity.RESULT_OK || data==null || data.getData()==null || closed || worker!=null) return true;
        final Uri uri=data.getData();
        if (!"content".equals(uri.getScheme())) { message(R.string.gp_picker);return true; }
        final boolean exporting=request!=IMPORT;
        progress=ProgressDialog.show(activity,null,str(exporting?R.string.gp_writing:R.string.gp_reading),true,false);
        worker=new Thread(()->{
            File folder=null;
            try {
                if (exporting) {
                    exportTo(uri,request-EXPORT);
                    activity.runOnUiThread(()->{if (finishJob()) message(R.string.gp_done);});
                } else {
                    folder=new File(new File(activity.getFilesDir(),FOLDER),UUID.randomUUID().toString());
                    check(folder.mkdirs());
                    Profile profile=stage(uri,folder);
                    final File ready=folder;
                    activity.runOnUiThread(()->{
                        if (finishJob()) preview(profile,ready); else discard(ready);
                    });
                    folder=null;
                }
            } catch (Exception | OutOfMemoryError failure) {
                int error=failure instanceof TooLarge?R.string.gp_large:failure instanceof Unsupported?R.string.gp_version:
                        exporting?R.string.gp_export_error:R.string.gp_import_error;
                activity.runOnUiThread(()->{if (finishJob()) message(error);});
            } finally { discard(folder); }
        },"glow-preset-zip");
        worker.start();return true;
    }
    private boolean finishJob() {
        worker=null;
        if (progress!=null) { progress.dismiss(); progress=null; }
        return !closed && !activity.isFinishing();
    }
    private InputStream media(int kind) throws IOException {
        if (kind==0) return null;
        if (kind==1 && APP.picUri.isEmpty() && !APP.picPath.isEmpty()) return new FileInputStream(APP.picPath);
        Uri local=Uri.parse(kind==1?APP.picUri:GlowTheme.videoUri);
        InputStream in=activity.getContentResolver().openInputStream(local);check(in!=null);return in;
    }
    private void exportTo(Uri uri,int flags) throws IOException {
        int kind=(flags&1)!=0?GlowTheme.bgKind:0;
        String icon=(flags&2)!=0?"include":GlowTheme.customIcon?"keep":"default";
        Profile profile=snapshot(sp.getAll(),GlowTheme.preset,kind,APP.useBgcolor,icon);
        File tmp=File.createTempFile("glow-out-",".zip",activity.getCacheDir());
        try {
            try (InputStream bg=media(kind); InputStream ic="include".equals(icon)?new FileInputStream(GlowIconManager.iconFile(activity)):null;
                 OutputStream sink=new FileOutputStream(tmp)) { write(sink,profile,bg,ic); }
            try (InputStream in=new FileInputStream(tmp);OutputStream out=activity.getContentResolver().openOutputStream(uri,"w")) {
                copy(in,out,MAX_ZIP,null);
            }
        } finally { tmp.delete(); }
    }
    private Profile stage(Uri uri,File folder) throws IOException {
        File tmp=File.createTempFile("glow-in-",".zip",activity.getCacheDir());
        Profile p;
        try {
            try (InputStream in=activity.getContentResolver().openInputStream(uri); OutputStream out=new FileOutputStream(tmp)) {
                copy(in,out,MAX_ZIP,null);
            }
            p=unpack(tmp,folder);
        } finally { tmp.delete(); }
        if (p.media==1) {
            Bitmap image=Utils.loadBackgroundSource(activity,Uri.fromFile(new File(folder,IMAGE)).toString(),"");
            check(image!=null); image.recycle();
        } else if (p.media==2) {
            MediaMetadataRetriever v=new MediaMetadataRetriever();
            try (FileInputStream source=new FileInputStream(new File(folder,VIDEO))) {
                v.setDataSource(source.getFD());
                check("yes".equalsIgnoreCase(v.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)));
                check(Long.parseLong(v.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION))>0);
            } finally { v.release(); }
        }
        if ("include".equals(p.icon)) {
            String path=new File(folder,ICON).getPath();
            BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;
            BitmapFactory.decodeFile(path,bounds);
            check("image/png".equals(bounds.outMimeType) && bounds.outWidth==512 && bounds.outHeight==512);
            Bitmap icon=BitmapFactory.decodeFile(path);check(icon!=null);icon.recycle();
        }
        return p;
    }
    private void preview(Profile p,File dir) {
        pending=dir;
        int id=p.number("glow_preset",4); GlowSet set=GlowSet.of(id);
        String name=activity.getResources().getStringArray(R.array.opt_glow_preset)[id];
        String media=str(p.media==0?R.string.gp_no_media:p.media==1?R.string.glow_bg_image:R.string.glow_bg_video);
        if (p.media!=0 && p.hidden) media+=str(R.string.gp_hidden);
        String icon=str(p.icon.equals("include")?R.string.glow_custom_icon:p.icon.equals("default")?R.string.glow_default_icon:R.string.gp_keep);
        String summary=activity.getString(R.string.gp_summary,name,p.number("ttsize",set.timerSp),p.number("stsize",set.moveSp),
                p.number("glow_snd_volume",80),media,icon);
        dialog=new com.dctimer.activity.GlassDialogBuilder(activity).setTitle(R.string.gp_preview).setMessage(summary)
                .setNegativeButton(R.string.btn_cancel,null).setPositiveButton(R.string.background_apply,(d,w)->apply(p,dir)).create();
        dialog.setOnDismissListener(d->{ if (pending==dir) { discard(dir); pending=null; } });
        dialog.show();
    }
    private void apply(Profile p,File dir) {
        if (closed || pending!=dir) return;
        Map<String,?> before=sp.getAll();
        SharedPreferences.Editor e=sp.edit();
        for (String k:STYLE) e.remove(k);
        if (p.media!=0) {
            e.putInt(GlowTheme.KEY_BG_KIND,p.media);
            String local=Uri.fromFile(new File(dir,p.attachment())).toString();
            if (p.media==1) e.putString("picuri",local).remove("picpath").remove("bg_x").remove("bg_y").remove("bg_zoom");
            else e.putString(GlowTheme.KEY_VIDEO_URI,local);
        }
        e.putBoolean("bgcolor",p.hidden);
        if ("include".equals(p.icon)) e.putBoolean(GlowTheme.KEY_ICON,true).putString(ICON_GROUP,dir.getName());
        else if ("default".equals(p.icon)) e.putBoolean(GlowTheme.KEY_ICON,false).remove(ICON_GROUP);
        for (Map.Entry<String,Object> entry:p.values.entrySet()) put(e,entry.getKey(),entry.getValue());
        if (!e.commit()) {
            SharedPreferences.Editor undo=sp.edit();
            for (String key:STYLE) put(undo,key,before.get(key));
            for (String key:new String[]{"bgcolor","picuri","picpath","bg_x","bg_y","bg_zoom",ICON_GROUP,
                    GlowTheme.KEY_ICON,GlowTheme.KEY_BG_KIND,GlowTheme.KEY_VIDEO_URI}) put(undo,key,before.get(key));
            undo.apply(); message(R.string.gp_import_error); return;
        }
        pending=null;
        refresh.run();
        // Only prune superseded imported copies inside the private preset directory.
        prune(dir.getParentFile());
        message(R.string.gp_applied);
    }
    private static void put(SharedPreferences.Editor e,String k,Object v) {
        if (v instanceof Integer) e.putInt(k,(Integer)v);
        else if (v instanceof Boolean) e.putBoolean(k,(Boolean)v);
        else if (v instanceof Float) e.putFloat(k,(Float)v);
        else if (v instanceof String) e.putString(k,(String)v);
        else e.remove(k);
    }
    private void prune(File root) {
        File[] dirs=root.listFiles(); if (dirs==null) return;
        for (File dir:dirs) {
            if (!dir.getName().matches("[0-9a-f-]{36}") || !dir.isDirectory()) continue;
            File image=new File(dir,IMAGE),video=new File(dir,VIDEO);
            if (!Uri.fromFile(image).toString().equals(sp.getString("picuri",""))) image.delete();
            if (!Uri.fromFile(video).toString().equals(sp.getString(GlowTheme.KEY_VIDEO_URI,""))) video.delete();
            if (!dir.getName().equals(sp.getString(ICON_GROUP,""))) new File(dir,ICON).delete();
            dir.delete();
        }
    }
    private static void discard(File dir) {
        if (dir==null) return;
        for (String name:new String[]{IMAGE,VIDEO,ICON}) new File(dir,name).delete();
        dir.delete();
    }
    public void close() {
        closed=true;
        if (worker!=null) worker.interrupt();
        if (progress!=null) { progress.dismiss();progress=null; }
        if (dialog!=null) dialog.dismiss();
        discard(pending);pending=null;
    }
}
