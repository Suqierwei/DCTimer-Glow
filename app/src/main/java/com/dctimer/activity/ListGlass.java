package com.dctimer.activity;

import android.graphics.*;
import android.graphics.drawable.*;
import android.view.View;
import android.widget.Switch;
import com.dctimer.R;

public final class ListGlass {
    public static boolean on(View v){return v.getContext().getSharedPreferences("dctimer",0).getBoolean("studio.glass",true);}
    static void secondary(View root,View toolbar){
        if(root==null||toolbar==null||!on(root))return;
        if(root instanceof android.view.ViewGroup && ((android.view.ViewGroup)root).getChildCount()>0)root=((android.view.ViewGroup)root).getChildAt(0);
        boolean n=night(root);
        root.setBackgroundDrawable(new Paper(root,root,null,n));
        int inset=Math.round(4*root.getResources().getDisplayMetrics().density);
        GradientDrawable bar=card(toolbar,true,true,n?0xb72e3543:0xaaffffff);
        bar.setStroke(1,n?0x46ffffff:0xdeffffff);
        int l=toolbar.getPaddingLeft(),t=toolbar.getPaddingTop(),r=toolbar.getPaddingRight(),b=toolbar.getPaddingBottom();
        toolbar.setBackgroundDrawable(new InsetDrawable(bar,inset));toolbar.setPadding(l,t,r,b);
    }
    static boolean night(View v){return (v.getResources().getConfiguration().uiMode&48)==32;}
    static int readingVeil(boolean night){return night?0xae0b1628:0x9cffffff;}
    public static void header(android.widget.TextView label){
        boolean dark=night(label);
        if(on(label)){
            label.setBackgroundDrawable(card(label,true,true,dark?0xcd14243a:0xc9f6faff));
            label.setTextColor(dark?0xffbcdcff:0xff154578);
        }else{
            label.setBackgroundResource(R.color.colorBackground);
            label.setTextColor(androidx.core.content.ContextCompat.getColor(label.getContext(),R.color.colorAccent));
        }
    }
    private static GradientDrawable card(View v,boolean first,boolean last,int color){
        float dp=v.getResources().getDisplayMetrics().density;
        GradientDrawable bg=new GradientDrawable();float a=first?dp*20:0,b=last?dp*20:0;
        bg.setCornerRadii(new float[]{a,a,a,a,b,b,b,b});bg.setColor(color);return bg;
    }
    public static void row(View v,View divider,boolean first,boolean last){
        if(!on(v))return;
        float dp=v.getResources().getDisplayMetrics().density;
        int l=v.getPaddingLeft(),t=v.getPaddingTop(),r=v.getPaddingRight(),b=v.getPaddingBottom();
        if(GlassControls.clear(v)){
            if(!(v.getBackground() instanceof ClearRow))v.setBackgroundDrawable(new ClearRow(v));
            divider.setVisibility(View.GONE);
        }else{
            StateListDrawable state=new StateListDrawable();
            state.addState(new int[]{android.R.attr.state_pressed},card(v,first,last,night(v)?0xb43c5279:0xc9c6e2ff));
            state.addState(new int[0],card(v,first,last,night(v)?0x90252a36:0xa6ffffff));
            v.setBackgroundDrawable(state);
            divider.setBackgroundColor(night(v)?0x15ffffff:0x12627d99);
        }
        v.setPadding(l,t,r,b);
        Switch sw=v.findViewById(R.id.check_accessory);
        if(sw!=null && android.os.Build.VERSION.SDK_INT>=21){
            if(sw.getVisibility()!=View.VISIBLE || sw.getThumbDrawable() instanceof RailLens)return;
            int width=Math.round(RailLens.TRACK_DP*dp);
            sw.setShowText(false);sw.setSwitchMinWidth(width);
            RailLens thumb=new RailLens(sw);
            StateListDrawable track=new StateListDrawable();
            for(int i=0;i<2;i++){
                GradientDrawable rail=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                        i==0?new int[]{0xf20956cd,0xef1478e7,0xeb339bfa}:
                        night(v)?new int[]{0xdf48586d,0xdb5e7086,0xda768ca4}:
                        new int[]{0xcf52647e,0xc96d8097,0xc38495aa});
                rail.setCornerRadius(11*dp);rail.setSize(width,Math.round(22*dp));
                rail.setStroke(Math.max(1,Math.round(dp*.6f)),0x50ffffff);
                int gap=Math.round(4*dp);
                track.addState(i==0?new int[]{android.R.attr.state_checked}:new int[0],new InsetDrawable(rail,0,gap,0,gap));
            }
            if(android.os.Build.VERSION.SDK_INT>=23){sw.setTrackTintList(null);sw.setThumbTintList(null);}
            sw.setTrackDrawable(track);sw.setThumbDrawable(thumb);sw.setSplitTrack(false);
        }
    }
    static void apply(MainActivity a,boolean enabled,LiquidPanel.Scene scene,View frame){
        View settings=a.findViewById(R.id.tab_settings),result=a.findViewById(R.id.tab_result);
        View list=a.findViewById(R.id.lv_settings);float dp=a.getResources().getDisplayMetrics().density;
        boolean night=night(settings);
        int inset=enabled?(int)(dp*12):0;
        list.setPadding(inset,0,inset,inset);
        Bitmap soft=null;
        if(enabled && scene!=null && GlassControls.clear(settings)){
            soft=scene.sharp;
        }else if(enabled && scene!=null){
            int w=scene.w,h=scene.h;
            int[] tmp=new int[w*h],buf=new int[w*h];int rad=Math.max(2,(int)(dp*12*scene.sx));
            for(int i=0;i<2;i++){LiquidPanel.Scene.box(i==0?scene.rgb:buf,tmp,w,h,rad);LiquidPanel.Scene.box(tmp,buf,h,w,rad);}
            soft=Bitmap.createBitmap(buf,w,h,Bitmap.Config.ARGB_8888);
        }
        // Filter once for text rows, never recapture a moving list into a lens.
        Bitmap readable=soft;
        if(enabled && scene!=null && GlassControls.clear(settings)){
            try{readable=scene.sheet();}catch(OutOfMemoryError ignored){readable=soft;}
        }
        for(View page:new View[]{settings,result}){
            Bitmap image=page==settings?readable:soft;
            if(enabled){
                Drawable old=page.getBackground();
                if(!(old instanceof Paper) || ((Paper)old).bitmap!=image || ((Paper)old).night!=night
                        || ((Paper)old).clear!=(image!=null && GlassControls.clear(page)))
                    page.setBackgroundDrawable(new Paper(page,frame,image,night));
            }
            else if(page.getBackground() instanceof Paper)page.setBackgroundResource(R.color.colorBackground);
        }
        View strip=a.findViewById(R.id.setting_section_scroll);
        if(enabled)strip.setBackgroundDrawable(card(strip,true,true,night?0xc7162235:0xc5f6faff));
        else strip.setBackgroundResource(R.color.colorBackground);
        for(int id:new int[]{R.id.btn_session,R.id.btn_clear,R.id.btn_session_mean}){
            View v=a.findViewById(id);if(v==null)continue;
            if(enabled)v.setBackgroundDrawable(card(v,true,true,GlassControls.clear(v)?(night?0x38272733:0x30ffffff):(night?0x74272733:0x85ffffff)));else v.setBackgroundResource(R.drawable.item_background);
        }
    }
    static final class Paper extends Drawable {
        final boolean clear;final View host,frame;final boolean night;final Bitmap bitmap;final Paint paint=new Paint(3);
        final int[] a=new int[2],b=new int[2];final RectF area=new RectF();Shader veil;
        Paper(View v,View f,Bitmap bg,boolean dark){host=v;frame=f;bitmap=bg;night=dark;clear=bg!=null && GlassControls.clear(v);}
        @Override protected void onBoundsChange(Rect bounds){veil=null;}
        public void draw(Canvas c){
            if(getBounds().isEmpty())return;
            if(clear && (host.getId()==R.id.tab_settings || host.getId()==R.id.tab_result)){
                // The Activity already paints the sharp wallpaper. Leave the gaps clear.
                return;
            }
            if(bitmap!=null){host.getLocationInWindow(a);frame.getLocationInWindow(b);float x=b[0]-a[0],y=b[1]-a[1];area.set(x,y,x+frame.getWidth(),y+frame.getHeight());paint.setShader(null);c.drawBitmap(bitmap,null,area,paint);}
            if(veil==null)veil=new LinearGradient(0,0,getBounds().width()*.46f,getBounds().height(),night?new int[]{0xc31e2838,0xd6181b25,0xc8252434}:new int[]{0xb1b5d5ff,0x99e7dbff,0xa2b7f3e7},null,Shader.TileMode.CLAMP);
            if(bitmap==null)c.drawColor(night?0xff151724:0xfff2f3f8);paint.setShader(veil);paint.setAlpha(clear?156:255);c.drawRect(getBounds(),paint);paint.setAlpha(255);
        }
        public int getOpacity(){return PixelFormat.TRANSLUCENT;}public void setAlpha(int a){paint.setAlpha(a);}public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}
    }
}
