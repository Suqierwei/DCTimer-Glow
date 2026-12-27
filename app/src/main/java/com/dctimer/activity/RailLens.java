package com.dctimer.activity;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewParent;
import android.widget.Switch;
import com.qyin.liquidglass.GlassMotion;
import com.qyin.liquidglass.GlassStyle;

/** Native controls own progress. Draw the rail and its thumb in one coordinate system. */
public final class RailLens extends Drawable {
    // Switch measures at least two intrinsic thumb widths, regardless of minWidth.
    static final int TRACK_DP=48;
    private GlassDialogBuilder.Sheet thumbSheet;
    private final Shader pearl=new LinearGradient(0,0,0,1,
            new int[]{0xfaffffff,0xbdeff8ff,0xe6f9fdff},null,Shader.TileMode.CLAMP);
    private final View host;
    private final Switch toggle;
    private final float dp;
    private final GlassStyle style=new GlassStyle();
    private final GlassMotion motion;
    private final Paint p=new Paint(3);
    private final RectF rail=new RectF(),area=new RectF();
    private final Shader active=new LinearGradient(0,0,1,0,0xff196bdb,0xff36b6ef,Shader.TileMode.CLAMP);
    private final Shader bead=new RadialGradient(.35f,.2f,.85f,
            new int[]{0xffffffff,0xfff4fbff,0xffd1ebff},null,Shader.TileMode.CLAMP);
    private final Matrix matrix=new Matrix();
    private final Shader rim=new LinearGradient(0,0,1,1,
            new int[]{0xffffffff,0x90ffffff,0x3b305380,0xf0ffffff},new float[]{0,.34f,.68f,1},Shader.TileMode.CLAMP);
    private boolean dark;
    private int alpha=255;
    public RailLens(View v){
        host=v;toggle=v instanceof Switch?(Switch)v:null;dp=v.getResources().getDisplayMetrics().density;
        motion=new GlassMotion(toggle==null?GlassMotion.SLIDER:GlassMotion.SWITCH);
        style.material=0;style.clarity=1;style.frost=.24f;style.reflection=GlassStyle.Reflection.CRYSTAL;
        style.opacity=.58f;style.glint=true;style.elasticity=.7f;
    }
    public void seek(Canvas c,float x,float y,float left,float right,boolean reversed){
        if(y<=0 || right<=left)return;
        stepMotion();
        float pressure=Math.max(0,Math.min(1,motion.pressure));
        float r=Math.min((9+1.5f*pressure)*dp,y*.78f),half=1.75f*dp;
        p.setStyle(Paint.Style.FILL);p.setShader(null);
        p.setColor(ListGlass.night(host)?0x706e9abd:0x556483a2);
        rail.set(left,y-half,right,y+half);c.drawRoundRect(rail,half,half,p);
        if(reversed)rail.left=x;else rail.right=x;
        matrix.setScale(reversed?left-right:right-left,1);matrix.postTranslate(reversed?right:left,0);
        active.setLocalMatrix(matrix);p.setColor(Color.WHITE);p.setShader(active);
        if(!host.isEnabled())p.setAlpha(95);
        if(!rail.isEmpty())c.drawRoundRect(rail,half,half,p);
        // No offscreen texture, erasure or auto-quality switch during a drag.
        p.setShader(null);p.setColor((Math.round(23+25*pressure)<<24)|0x2287ea);
        c.drawCircle(x,y,r+dp*(2+2*pressure),p);
        p.setColor(host.isEnabled()?0xff368cde:0xff91a3b4);c.drawCircle(x,y,r,p);
        matrix.setScale(2*r,2*r);matrix.postTranslate(x-r,y-r);bead.setLocalMatrix(matrix);
        p.setShader(bead);p.setColor(Color.WHITE);c.drawCircle(x,y,r-1.25f*dp,p);p.setShader(null);
    }
    private ListGlass.Paper paper(){
        for(ViewParent node=host.getParent();node instanceof View;node=node.getParent()){
            Drawable bg=((View)node).getBackground();
            if(bg instanceof ListGlass.Paper)return (ListGlass.Paper)bg;
        }
        return null;
    }
    private void drawSwitch(Canvas c,float r){
        ListGlass.Paper paper=paper();
        if(paper!=null && paper.bitmap!=null && !paper.bitmap.isRecycled()){
            if(thumbSheet==null || thumbSheet.backdrop!=paper.bitmap){
                thumbSheet=new GlassDialogBuilder.Sheet(toggle,dp,dark,true);
                thumbSheet.bind(paper.frame,paper.bitmap);
            }
            thumbSheet.drawSample(c,area,r,150);
        }else thumbSheet=null;
        matrix.setScale(1,area.height());matrix.postTranslate(0,area.top);
        pearl.setLocalMatrix(matrix);p.setShader(pearl);p.setColor(Color.WHITE);
        p.setAlpha(Math.round(226-42*Math.max(0,Math.min(1,motion.pressure))));
        c.drawRoundRect(area,r,r,p);p.setShader(null);
    }
    private void stepMotion(){
        boolean held=host.isEnabled()&&host.isPressed();
        if(held!=motion.held()){
            if(held)motion.begin(style.reduced());else motion.end(false,true,style);
        }
        if(motion.frame(System.nanoTime(),style)){
            if(Build.VERSION.SDK_INT>=16)host.postInvalidateOnAnimation();else host.postInvalidateDelayed(16);
        }
    }
    private void render(Canvas c,float x,float y,float width,float height){
        if(width<1||height<1)return;
        dark=ListGlass.night(host);stepMotion();
        float sx=motion.sx,sy=motion.sy;
        if(toggle!=null)sx=Math.min(sx,TRACK_DP*.5f*dp/width);
        float w=width*sx/2,h=height*sy/2,r=Math.min(w,h);
        area.set(x-w,y-h,x+w,y+h);
        p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(0x34112846);
        area.offset(0,dp);c.drawRoundRect(area,r,r,p);area.offset(0,-dp);
        drawSwitch(c,r);
        p.setStyle(Paint.Style.FILL);p.setShader(null);
        p.setColor(toggle!=null?(toggle.isChecked()?0x28b6e1ff:0x24ffffff):dark?0x24265580:0x20ffffff);
        c.drawRoundRect(area,r,r,p);
        matrix.setScale(area.width(),area.height());matrix.postTranslate(area.left,area.top);rim.setLocalMatrix(matrix);
        p.setShader(rim);p.setColor(Color.WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.85f*dp);
        c.drawRoundRect(area,r,r,p);p.setShader(null);p.setStyle(Paint.Style.FILL);
    }
    @Override public void draw(Canvas c){
        if(toggle==null || getBounds().isEmpty() || toggle.getTrackDrawable()==null)return;
        Rect b=getBounds();int save=alpha<255?c.saveLayerAlpha(new RectF(b),alpha,Canvas.ALL_SAVE_FLAG):-1;
        render(c,b.exactCenterX(),b.exactCenterY(),22*dp,22*dp);
        if(save>=0)c.restoreToCount(save);
    }
    public void release(){motion.idle();thumbSheet=null;}
    @Override public boolean isStateful(){return true;}
    @Override protected boolean onStateChange(int[] states){invalidateSelf();return true;}
    @Override public int getIntrinsicWidth(){return toggle==null?Math.round(30*dp):Math.round(TRACK_DP*dp)/2;}
    @Override public int getIntrinsicHeight(){return Math.round(30*dp);}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    @Override public void setAlpha(int value){alpha=value;invalidateSelf();}
    @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);invalidateSelf();}
}
