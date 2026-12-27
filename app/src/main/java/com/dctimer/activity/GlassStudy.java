package com.dctimer.activity;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.widget.SeekBar;

/** Small colour study for the glass controls. Uses the same material as the home screen. */
final class GlassStudy extends android.widget.FrameLayout {
    final SeekBar[] params;
    private final float dp;
    private final View sample;
    private final android.widget.TextView label;
    boolean clear;
    private int lastBlur=-1;
    private LiquidPanel.Scene scene;
    GlassStudy(Context context,SeekBar[] bars){
        super(context);params=bars;dp=getResources().getDisplayMetrics().density;
        sample=new View(context){
            final Paint p=new Paint(3); final RectF area=new RectF();
            Shader sky,sun;
            protected void onSizeChanged(int w,int h,int ow,int oh){
                if(w<1||h<1)return;
                sky=new LinearGradient(0,0,w,h,new int[]{0xff18233d,0xff9c4955,0xfff6a46c,0xff442035,0xff1e1940},new float[]{0,.29f,.46f,.65f,1},Shader.TileMode.CLAMP);
                sun=new RadialGradient(w*.33f,h*1.12f,w*.48f,new int[]{0xff4b1427,0xffb55332,0xffffdc9e,0x00ffae83},new float[]{0,.59f,.69f,.78f},Shader.TileMode.CLAMP);
            }
            protected void onDraw(Canvas c){area.set(0,0,getWidth(),getHeight());p.setShader(sky);c.drawRoundRect(area,20*dp,20*dp,p);p.setShader(sun);c.drawRoundRect(area,20*dp,20*dp,p);}
        };
        addView(sample,-1,-1);label=new android.widget.TextView(context);label.setText("♡     12.36     ✧");label.setGravity(17);label.setTextColor(Color.WHITE);label.setTextSize(19);label.setShadowLayer(3,0,1,0x99000000);
        addView(label,new LayoutParams((int)(180*dp),(int)(58*dp),17));
    }
    protected void onSizeChanged(int w,int h,int oldW,int oldH){lastBlur=-1;post(this::refresh);}
    void refresh(){removeCallbacks(update);postDelayed(update,32);}
    private final Runnable update=this::render;
    private void render(){
        if(getWidth()<1||sample.getWidth()<1||params[2]==null)return;
        int b=params[1].getProgress();
        if(lastBlur!=b){scene=new LiquidPanel.Scene(this,sample,b);lastBlur=b;}
        LiquidPanel panel=new LiquidPanel(label,this,LiquidPanel.SAMPLE,true,params[0].getProgress(),params[2].getProgress(),scene);
        panel.clear=clear;label.setBackgroundDrawable(panel);
    }
}
