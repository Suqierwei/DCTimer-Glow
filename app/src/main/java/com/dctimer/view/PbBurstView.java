package com.dctimer.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.TextView;
import java.util.Random;

/** One cancellable clock drives the record burst and both side cannons. */
public final class PbBurstView extends View {
    static final int PAPER=128, STARS=40, EMOJI=48;
    static final int DURATION=2600, CANNONS=300;
    private static final String[] GLYPHS={"🎉","🎊","🎊","🎉","🏆","✨","🎉","🎊","⭐","🎈","🥳","💫"};
    private static final int[] COLORS={0xffff547f,0xffffb323,0xffffd856,0xff28d6ac,
            0xff21bdf7,0xff5078ff,0xffab63ff,0xfffa6fc2,0xffff7653};
    private static final class Piece {
        float x,y,travel,rise,gravity,drift,spin,angle,size,baseline,start,life;
        int color;
        String glyph;
    }
    private final Piece[] pieces=new Piece[PAPER+STARS+EMOJI];
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint type=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF digits=new RectF(),shape=new RectF();
    private final float dp;
    private final Random random=new Random();
    private TextView pending;
    private ValueAnimator clock;
    private float seconds;

    public PbBurstView(Context context,AttributeSet attrs){
        super(context,attrs);
        dp=getResources().getDisplayMetrics().density;
        type.setTextAlign(Paint.Align.CENTER);
    }

    public void burst(TextView timer){
        clear();
        if(Build.VERSION.SDK_INT>=26 && !ValueAnimator.areAnimatorsEnabled())return;
        // No size check here. The first draw follows layout even on a cold page.
        pending=timer;
        setVisibility(VISIBLE);
        invalidate();
    }

    public void clear(){
        pending=null;
        ValueAnimator old=clock;
        clock=null;
        if(old!=null)old.cancel();
        if(getVisibility()!=INVISIBLE)setVisibility(INVISIBLE);
    }

    @Override protected void onDetachedFromWindow(){clear();super.onDetachedFromWindow();}

    private void begin(TextView timer){
        pending=null;
        if(!timer.isShown() || timer.getParent()!=getParent()){clear();return;}
        if(timer instanceof GlowDigits)((GlowDigits)timer).digitBounds(digits);
        else digits.set(0,0,timer.getWidth(),timer.getHeight());
        timer.getMatrix().mapRect(digits);
        digits.offset(timer.getLeft()-getLeft(),timer.getTop()-getTop());
        if(digits.isEmpty() || !RectF.intersects(digits,new RectF(0,0,getWidth(),getHeight())))
            digits.set(.3f*getWidth(),.32f*getHeight(),.7f*getWidth(),.40f*getHeight());
        for(int i=0;i<pieces.length;i++){
            if(pieces[i]==null)pieces[i]=new Piece();
            launch(pieces[i],i);
        }
        seconds=0;
        ValueAnimator next=ValueAnimator.ofFloat(0,1);
        clock=next;
        next.setInterpolator(new LinearInterpolator());
        next.setDuration(DURATION);
        next.addUpdateListener(a->{
            if(clock!=a)return;
            seconds=a.getAnimatedFraction()*DURATION*.001f;
            invalidate();
        });
        next.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator a){
                if(clock==a){clock=null;setVisibility(INVISIBLE);}
            }
        });
        next.start();
    }

    private float range(float low,float high){return low+(high-low)*random.nextFloat();}
    private void launch(Piece p,int i){
        int side=(i&1)==0?-1:1;
        boolean cannon=(i&2)!=0;
        boolean emoji=i>=PAPER+STARS,star=!emoji && i>=PAPER;
        float w=getWidth(),h=getHeight();
        p.color=COLORS[random.nextInt(COLORS.length)];
        p.size=dp*(emoji?range(19,33):star?range(3,7):range(3.8f,7));
        if(emoji){
            p.glyph=GLYPHS[(i-PAPER-STARS)%GLYPHS.length];
            type.setTextSize(p.size);
            p.baseline=-(type.ascent()+type.descent())*.5f;
        }
        p.start=(cannon?CANNONS*.001f:0)+(i%8<4?0:range(0,.10f));
        p.life=star?range(.55f,1.05f):range(1.8f,2.20f);
        p.angle=emoji?range(-24,24):range(0,360);
        p.spin=emoji?range(-68,68):range(-650,650);
        p.drift=dp*range(4,17);
        if(cannon){
            // Inward fans from the lower corners. Aim in screen units, not pixels.
            p.x=side<0?.035f*w:.965f*w;
            p.y=h*range(.78f,.86f);
            p.travel=-side*w*range(.10f,.83f);
            float apex=range(.48f,.74f);
            float climb=h*range(.36f,.82f);
            p.gravity=climb/(apex*apex);
            p.rise=2*climb/apex;
        }else{
            float spread=Math.min(digits.width()*.48f,w*.29f);
            p.x=Math.max(.10f*w,Math.min(.90f*w,digits.centerX()+side*spread));
            p.y=digits.centerY()+range(-6,6)*dp;
            p.travel=side*w*range(-.39f,.32f);
            float apex=range(.26f,.60f);
            float climb=Math.max(32*dp,Math.min(h*.48f,p.y*.95f))*range(.24f,1.06f);
            p.gravity=climb/(apex*apex);
            p.rise=2*climb/apex;
            if(i%9==0){p.rise=-range(35,140)*dp;p.gravity=h*.44f;}
        }
    }

    @Override protected void onDraw(Canvas c){
        if(getWidth()<=0 || getHeight()<=0)return;
        if(pending!=null)begin(pending);
        if(clock==null)return;
        float t=seconds;
        halo(c,t,.62f,0xffffb323);
        halo(c,t-.10f,.74f,0xff43caff);
        paint.setStyle(Paint.Style.FILL);
        // Positions are analytic, so a dropped frame never slows individual pieces.
        for(int i=0;i<pieces.length;i++){
            Piece p=pieces[i];
            float age=t-p.start;
            if(age<0 || age>=p.life)continue;
            float x=p.x+p.travel*(1-(float)Math.exp(-2.8f*age))
                    +p.drift*(float)Math.sin(age*6+p.angle)*Math.min(1,age*2);
            float y=p.y+age*(p.gravity*age-p.rise);
            float size=p.size;
            if(x < -size || x>getWidth()+size || y < -size || y>getHeight()+size)continue;
            float gap=Math.max(Math.abs(x-digits.centerX())-digits.width()*.5f,
                    Math.abs(y-digits.centerY())-digits.height()*.5f);
            float alpha=Math.min(1,(p.life-age)/.38f)*Math.max(0,Math.min(1,(gap+size*.15f)/(size+dp*6)));
            if(alpha<=.01f)continue;
            float angle=p.angle+age*p.spin;
            int save=c.save();
            c.translate(x,y);c.rotate(angle);
            if(p.glyph!=null){
                type.setTextSize(size);type.setAlpha(Math.round(255*alpha));
                c.drawText(p.glyph,0,p.baseline,type);
            }else{
                paint.setColor(p.color);paint.setAlpha(Math.round(255*alpha));
                if(i>=PAPER){
                    float thin=size*.17f;
                    shape.set(-thin,-size,thin,size);c.drawRoundRect(shape,thin,thin,paint);
                    shape.set(-size,-thin,size,thin);c.drawRoundRect(shape,thin,thin,paint);
                }else{
                    float fold=.15f+.4f*Math.abs((float)Math.cos(angle*.026f));
                    shape.set(-size*fold,-size,size*fold,size);
                    c.drawRoundRect(shape,dp,dp,paint);
                }
            }
            c.restoreToCount(save);
        }
    }

    private void halo(Canvas c,float age,float life,int color){
        if(age<0 || age>=life)return;
        float left=1-age/life;
        paint.setStyle(Paint.Style.STROKE);paint.setColor(color);
        paint.setStrokeWidth(dp*(1+3*left));paint.setAlpha(Math.round(160*left*left));
        float r=digits.height()*.55f+Math.min(190*dp,getWidth()*.48f)*(1-left*left);
        c.drawCircle(digits.centerX(),digits.centerY(),r,paint);
    }
}
