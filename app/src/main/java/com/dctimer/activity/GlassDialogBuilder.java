package com.dctimer.activity;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;

/** AppCompat still owns show/dismiss listeners, content, focus and button actions. */
public final class GlassDialogBuilder extends AlertDialog.Builder {
    public GlassDialogBuilder(Context context) { super(context); }
    public GlassDialogBuilder(Context context,int theme) { super(context,theme); }

    @Override public AlertDialog create() {
        AlertDialog dialog=super.create();
        attach(dialog);
        return dialog;
    }
    public static void attach(android.app.Dialog dialog){
        Context context=dialog.getContext();
        SharedPreferences prefs=context.getSharedPreferences("dctimer",Context.MODE_PRIVATE);
        Window window=dialog.getWindow();
        if(window==null || !prefs.getBoolean("studio.glass",true))return;
        float dp=context.getResources().getDisplayMetrics().density;
        boolean night=(context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
        boolean lightMode=prefs.getInt("liquid.mode",0)==3;
        while(context instanceof ContextWrapper && !(context instanceof Activity)) {
            Context next=((ContextWrapper)context).getBaseContext();
            if(next==context)break;
            context=next;
        }
        Activity owner=context instanceof Activity?(Activity)context:null;
        View decor=window.getDecorView();
        Sheet sheet=new Sheet(decor,dp,night);
        // DecorContext is not necessarily an Activity. Bind the actual host before first draw.
        if(!lightMode && owner instanceof MainActivity && !owner.isFinishing())
            ((MainActivity)owner).supplyGlassBackdrop(sheet);
        decor.setTag(com.dctimer.R.id.glass_sheet_source,sheet);
        window.setBackgroundDrawable(new InsetDrawable(sheet,Math.round(dp*8)));
        window.setDimAmount(.22f);
        decor.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){
            @Override public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob){
                if(r<=l||b<=t)return;
                v.removeOnLayoutChangeListener(this);
                style(v,night,dp);
            }
        });
    }

    private static void style(View v,boolean night,float dp){
        if(v instanceof ViewGroup){
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<group.getChildCount();i++)style(group.getChildAt(i),night,dp);
        } else if(v instanceof EditText || (v instanceof Button && !(v instanceof CompoundButton)) || v.getId()==com.dctimer.R.id.bt_bs){
            boolean done=v.getId()==com.dctimer.R.id.bt_done;
            boolean edit=v instanceof EditText;
            int x=v.getPaddingLeft(),y=v.getPaddingTop(),right=v.getPaddingRight(),bottom=v.getPaddingBottom();
            int[] state=edit?new int[]{android.R.attr.state_focused}:new int[]{android.R.attr.state_pressed};
            StateListDrawable bg=new StateListDrawable();
            for(int i=0;i<2;i++){
                GradientDrawable chip=new GradientDrawable();
                chip.setCornerRadius(dp*(edit?14:done?22:24));
                int base=i==0?0x625794fc:night?0x22ffffff:edit?0x65ffffff:0x48ffffff;
                if(Build.VERSION.SDK_INT>=16)chip.setOrientation(GradientDrawable.Orientation.TL_BR);
                if(Build.VERSION.SDK_INT>=16)chip.setColors(done?new int[]{0xe0299df6,0xed1756bb}:new int[]{base+0x14000000,base,base-0x0c000000});
                else chip.setColor(done?0xff1756bb:base);
                chip.setStroke(Math.max(1,Math.round(.7f*dp)),i==0?0xff579bff:night?0x60ffffff:0xafffffff);
                bg.addState(i==0?state:new int[0],new InsetDrawable(chip,Math.round(dp*2)));
            }
            if(Build.VERSION.SDK_INT>=21)v.setBackgroundTintList(null);
            v.setBackgroundDrawable(bg);
            int min=edit?Math.round(dp*12):0;
            v.setPadding(Math.max(x,min),y,Math.max(right,min),bottom);
            if(Build.VERSION.SDK_INT>=21 && !edit){v.setStateListAnimator(null);v.setElevation(0);}
        }
    }

    static final class Sheet extends Drawable {
        final View decor;final boolean clear;
        final float dp;
        final boolean night;
        final boolean row;
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        final RectF box=new RectF();
        BitmapShader sample;
        Bitmap backdrop;
        View sourceView;
        int imageWidth,imageHeight;
        final Matrix map=new Matrix();
        final int[] here=new int[2],there=new int[2];
        Shader rim;
        SheetRefraction optics;
        boolean incompatible;
        final float bend;
        int alpha=255;
        Sheet(View decor,float dp,boolean night){
            this(decor,dp,night,false);
        }
        Sheet(View decor,float dp,boolean night,boolean row){
            this.row=row;
            this.decor=decor;this.clear=GlassControls.clear(decor);this.dp=dp;this.night=night;
            bend=GlassControls.parameter(decor.getContext().getSharedPreferences("dctimer",0),2)*.01f;
        }
        void bind(View source,Bitmap bitmap){
            backdrop=bitmap;
            sourceView=source;imageWidth=bitmap.getWidth();imageHeight=bitmap.getHeight();
            sample=new BitmapShader(bitmap,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);invalidateSelf();
        }
        int veil(){
            if(row)return ListGlass.readingVeil(night);
            return clear?(night?0x88101b2a:0x68f7fbff):(night?0xb7111925:0xb8f6faff);
        }
        // Stable wallpaper input shared by the row and the native moving thumb.
        boolean drawSample(Canvas canvas,RectF area,float r,int opacity){
            paint.setStyle(Paint.Style.FILL);
            boolean valid=sample!=null && sourceView.getWidth()>0 && sourceView.getHeight()>0;
            if(valid){
                // Sample the shared texture directly, even on sheets larger than the 2 MP patch cap.
                decor.getLocationOnScreen(here);sourceView.getLocationOnScreen(there);
                map.setScale((float)sourceView.getWidth()/imageWidth,(float)sourceView.getHeight()/imageHeight);
                map.postTranslate(there[0]-here[0],there[1]-here[1]);sample.setLocalMatrix(map);
                paint.setColor(Color.WHITE);paint.setAlpha(opacity);paint.setShader(sample);
                if(Build.VERSION.SDK_INT>=33 && canvas.isHardwareAccelerated() && bend>0 && !incompatible){
                    try{
                        if(optics==null)optics=new SheetRefraction();
                        paint.setShader(optics.bind(sample,area,r,dp,row?bend*.68f:bend));
                    }catch(RuntimeException ex){incompatible=true;paint.setShader(sample);}
                }
                canvas.drawRoundRect(area,r,r,paint);
                paint.setShader(null);paint.setAlpha(255);
            }
            return valid;
        }
        @Override protected void onBoundsChange(Rect r){rim=null;}
        @Override public void draw(Canvas canvas){
            box.set(getBounds());
            if(row)box.inset(dp,dp*2.5f);else box.inset(dp*.5f,dp*.5f);
            if(box.isEmpty())return;
            float r=Math.min(dp*(row?24:26),Math.min(box.width(),box.height())*.5f);
            int saved=alpha<255?canvas.saveLayerAlpha(box,alpha,Canvas.ALL_SAVE_FLAG):-1;
            boolean valid=drawSample(canvas,box,r,255);
            paint.setColor(valid?veil():(night?0xff171d29:0xfff6f9fe));
            canvas.drawRoundRect(box,r,r,paint);
            if(rim==null)rim=new LinearGradient(box.left,box.top,box.right,box.bottom,
                    new int[]{0xd8ffffff,0x40ffffff,0x18263652,0x9effffff},null,Shader.TileMode.CLAMP);
            paint.setColor(Color.WHITE);paint.setShader(rim);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp*(row?.65f:.85f));
            canvas.drawRoundRect(box,r,r,paint);paint.setShader(null);
            if(saved>=0)canvas.restoreToCount(saved);
        }
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        @Override public void setAlpha(int value){alpha=value;invalidateSelf();}
        @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
    }
}
