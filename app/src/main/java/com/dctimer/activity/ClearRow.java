package com.dctimer.activity;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewParent;

/** Sample the wallpaper directly while scrolling; Qyin mesh for older renderers. */
final class ClearRow extends Drawable {
    private final View view;
    private final float dp;
    private final boolean dark;
    private final Paint paint=new Paint(3);
    private final RectF rect=new RectF();
    private QyinMaterial material;
    private GlassDialogBuilder.Sheet direct;
    private int alpha=255;
    private boolean pressed;
    ClearRow(View v){view=v;dp=v.getResources().getDisplayMetrics().density;dark=ListGlass.night(v);}
    @Override public boolean isStateful(){return true;}
    @Override protected boolean onStateChange(int[] states){
        boolean next=false;
        for(int state:states)if(state==android.R.attr.state_pressed)next=true;
        if(next==pressed)return false;
        pressed=next;invalidateSelf();return true;
    }
    public void draw(Canvas c){
        rect.set(getBounds());rect.inset(dp,dp*2.5f);
        if(rect.isEmpty())return;
        float r=Math.min(rect.height()/2,24*dp);
        ListGlass.Paper paper=null;
        for(ViewParent p=view.getParent();p instanceof View;p=p.getParent()){
            Drawable bg=((View)p).getBackground();
            if(bg instanceof ListGlass.Paper){paper=(ListGlass.Paper)bg;break;}
        }
        int save=alpha<255?c.saveLayerAlpha(rect,alpha,Canvas.ALL_SAVE_FLAG):-1;
        if(paper!=null && paper.bitmap!=null){
            if(direct==null || direct.backdrop!=paper.bitmap){
                direct=new GlassDialogBuilder.Sheet(view,dp,dark,true);
                direct.bind(paper.frame,paper.bitmap);
            }
            direct.setBounds(getBounds());direct.draw(c);
        }else{
            direct=null;
            if(material==null)material=new QyinMaterial(view);
            android.content.SharedPreferences prefs=view.getContext().getSharedPreferences("dctimer",0);
            material.draw(c,rect,r,paper==null?null:paper.bitmap,paper==null?null:paper.frame,
                    dark,GlassControls.parameter(prefs,0),GlassControls.parameter(prefs,2),
                    GlassControls.parameter(prefs,1),true,0);
        }
        if(pressed){paint.setColor(dark?0x36478bce:0x305b9fff);c.drawRoundRect(rect,r,r,paint);}
        if(save>=0)c.restoreToCount(save);
    }
    public void setAlpha(int a){alpha=a;invalidateSelf();}public void setColorFilter(ColorFilter f){paint.setColorFilter(f);invalidateSelf();}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
