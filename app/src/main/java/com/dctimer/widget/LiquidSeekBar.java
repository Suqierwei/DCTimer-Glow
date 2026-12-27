package com.dctimer.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.widget.SeekBar;
import com.dctimer.activity.ListGlass;
import com.dctimer.activity.RailLens;

/** Native SeekBar owns range, drag, cancellation, accessibility and keyboard interaction. */
public final class LiquidSeekBar extends SeekBar {
    private final RailLens lens;
    public LiquidSeekBar(Context c){this(c,null);}
    public LiquidSeekBar(Context c,AttributeSet a){
        super(c,a);lens=new RailLens(this);
        float dp=getResources().getDisplayMetrics().density;
        setMinimumHeight(Math.round(40*dp));
        int gutter=(int)Math.ceil(15*dp);setPadding(gutter,0,gutter,0);
    }
    @Override protected synchronized void onMeasure(int widthSpec,int heightSpec){
        super.onMeasure(widthSpec,heightSpec);
        if(ListGlass.on(this)){
            // Some platform SeekBars measure only the thin native progress drawable.
            int min=Math.round(40*getResources().getDisplayMetrics().density);
            setMeasuredDimension(getMeasuredWidthAndState(),resolveSize(Math.max(min,getMeasuredHeight()),heightSpec));
        }
    }
    @Override protected synchronized void onDraw(Canvas c){
        if(!ListGlass.on(this)){super.onDraw(c);return;}
        float left=getPaddingLeft(),right=getWidth()-getPaddingRight();
        if(right<=left)return;
        boolean rtl=android.os.Build.VERSION.SDK_INT>=17 && getLayoutDirection()==1;
        int min=android.os.Build.VERSION.SDK_INT>=26?getMin():0;
        float fraction=Math.max(0,Math.min(1,(getProgress()-min)/(float)Math.max(1,getMax()-min)));
        float x=left+(rtl?1-fraction:fraction)*(right-left);
        lens.seek(c,x,getHeight()/2f,left,right,rtl);
    }
    @Override protected void onDetachedFromWindow(){lens.release();super.onDetachedFromWindow();}
}
