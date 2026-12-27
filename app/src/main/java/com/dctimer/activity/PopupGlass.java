package com.dctimer.activity;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import java.lang.ref.WeakReference;

/** Popup windows reuse the Activity's known wallpaper without capturing its foreground. */
@androidx.annotation.Keep
public final class PopupGlass extends Drawable {
    static WeakReference<MainActivity> owner=new WeakReference<>(null);
    private GlassDialogBuilder.Sheet sheet;
    private final Paint p=new Paint(3);
    private final RectF box=new RectF();
    private View last;
    public PopupGlass(){}
    public void draw(Canvas c){
        MainActivity a=owner.get();
        View anchor=getCallback() instanceof View?(View)getCallback():null;
        if(a==null || anchor==null){p.setColor(anchor!=null && ListGlass.night(anchor)?0xff202331:0xfff7f8fa);box.set(getBounds());c.drawRoundRect(box,32,32,p);return;}
        float dp=anchor.getResources().getDisplayMetrics().density;
        if(anchor!=last){
            last=anchor;
            boolean night=ListGlass.night(anchor);
            sheet=new GlassDialogBuilder.Sheet(anchor,dp,night);
            if(ListGlass.on(anchor)&&a.getSharedPreferences("dctimer",0).getInt("liquid.mode",0)!=3){
                a.supplyGlassBackdrop(sheet);
            }
        }
        sheet.setBounds(getBounds());sheet.draw(c);
    }
    @Override public boolean getPadding(Rect r){MainActivity a=owner.get();int pad=a==null?16:(int)(a.getResources().getDisplayMetrics().density*10);r.set(pad,pad,pad,pad);return true;}
    public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    public void setAlpha(int a){}public void setColorFilter(ColorFilter f){}
}
