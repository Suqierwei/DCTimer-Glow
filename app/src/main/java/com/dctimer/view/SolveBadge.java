package com.dctimer.view;

import android.content.Context;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatTextView;
import com.dctimer.R;
import com.dctimer.model.SolveFeedback;

/** A non-interactive sibling, never part of the digits or their touch listener. */
public final class SolveBadge extends AppCompatTextView {
    private final float dp=getResources().getDisplayMetrics().density;
    private final Runnable hide=()->setVisibility(GONE);
    private TextView timer;

    public SolveBadge(Context context,AttributeSet attrs){super(context,attrs);}

    public void clear(){removeCallbacks(hide);setVisibility(GONE);}

    public void show(TextView digits,SolveFeedback change,boolean milliseconds,boolean comma){
        clear();
        if(change==null)return;
        timer=digits;
        long delta=change.fasterBy;
        boolean pb=change.recordBy>0;
        String line=delta==0?getResources().getString(R.string.solve_tie):getResources().getString(
                delta>0?R.string.solve_faster:R.string.solve_slower,SolveFeedback.seconds(delta,milliseconds,comma));
        if(pb)line=getResources().getString(R.string.solve_record,
                SolveFeedback.seconds(change.recordBy,milliseconds,comma))+"\n"+line;
        boolean dark=(getResources().getConfiguration().uiMode&48)==32;
        int[] colors=pb?(dark?new int[]{0xfb523915,0xfa49301a}:new int[]{0xfffff7d9,0xffffe5ad})
                :(dark?new int[]{0xf3213549,0xf3152539}:new int[]{0xfafaffff,0xf2e3f2ff});
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,colors);
        bg.setCornerRadius(dp*18);bg.setStroke(Math.max(1,Math.round(dp*.7f)),0x7fffffff);
        setBackgroundDrawable(bg);
        setTextColor(pb?(dark?0xffffe69b:0xff7a4005):delta>0?(dark?0xff83f2d7:0xff006855)
                :delta<0?(dark?0xffffc5ad:0xff9a3a20):(dark?0xffe6ecff:0xff284260));
        setText(line);setVisibility(VISIBLE);bringToFront();
        postDelayed(hide,pb?5500:3800);
    }

    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
        super.onLayout(changed,l,t,r,b);
        if(timer==null || timer.getParent()!=getParent())return;
        View page=(View)getParent();
        float baseline=timer.getBaseline();
        RectF digits=new RectF(timer.getPaddingLeft(),baseline+timer.getPaint().ascent(),
                timer.getWidth()-timer.getPaddingRight(),baseline+timer.getPaint().descent());
        timer.getMatrix().mapRect(digits);digits.offset(timer.getLeft(),timer.getTop());
        float x=digits.centerX()-getWidth()/2f, y=digits.bottom+6*dp;
        if(y+getHeight()>page.getHeight()-6*dp)y=digits.top-getHeight()-6*dp;
        setX(Math.max(6*dp,Math.min(x,page.getWidth()-getWidth()-6*dp)));
        setY(Math.max(0,Math.min(y,page.getHeight()-getHeight())));
    }
    @Override protected void onDetachedFromWindow(){clear();super.onDetachedFromWindow();}
}
