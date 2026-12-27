package com.dctimer.view;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import androidx.appcompat.widget.AppCompatTextView;

// Transform only the paint layer, never the timer's input surface.
public final class GlowDigits extends AppCompatTextView {
    private float dx,dy,zoom=1;
    private View frame;
    private BitmapShader art;
    private float sx,sy;
    private final Matrix matrix=new Matrix();
    private final Paint glass=new Paint(3);
    private final Path glyphs=new Path();
    private final int[] here=new int[2],origin=new int[2];
    private final Shader frost=new LinearGradient(0,0,0,1,
        new int[]{0xcbffffff,0x32243a58,0x58bceaff,0x09ffffff,0x49472e55,0xabffffff},
        new float[]{0,.13f,.35f,.57f,.88f,1},Shader.TileMode.CLAMP);
    public interface Gate { boolean idle(); }
    private Gate gate;
    public GlowDigits(Context c, AttributeSet attrs){super(c,attrs);}
    public void crystal(View root,Bitmap image,Gate ready){
        frame=root;gate=ready;art=null;
        if(image!=null && root.getWidth()>0 && root.getHeight()>0){
            sx=(float)root.getWidth()/image.getWidth();sy=(float)root.getHeight()/image.getHeight();
            art=new BitmapShader(image,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
        }
        invalidate();
    }
    public void place(float x,float y,float s){dx=x;dy=y;zoom=s;invalidate();}
    private final RectF placed=new RectF();
    // The timer studio moves just the paint. Decorations need its real position.
    void digitBounds(RectF out){
        float cx=(getWidth()+getPaddingLeft()-getPaddingRight())/2f;
        float cy=(getHeight()+getPaddingTop()-getPaddingBottom())/2f;
        float half=Math.min(getWidth()/2f,getPaint().measureText(getText().toString())*zoom/2+2);
        float h=Math.min(getHeight()/2f,getLineHeight()*zoom/2f);
        float tx=Math.max(half-cx,Math.min(getWidth()-half-cx,dx));
        float ty=Math.max(h-cy,Math.min(getHeight()-h-cy,dy));
        out.set(cx+tx-half,cy+ty-h,cx+tx+half,cy+ty+h);
    }
    @Override protected void onDraw(Canvas c){
        int save=c.save();
        float cx=(getWidth()+getPaddingLeft()-getPaddingRight())/2f;
        float cy=(getHeight()+getPaddingTop()-getPaddingBottom())/2f;
        digitBounds(placed);
        float tx=placed.centerX()-cx,ty=placed.centerY()-cy;
        c.translate(tx,ty);c.scale(zoom,zoom,cx,cy);
        boolean crystal=art!=null && gate!=null && gate.idle() && getLayout()!=null
                && getLineCount()==1 && zoom>0 && getTextSize()>32 && getText().toString().matches("[0-9.,:]+");
        if(!crystal)super.onDraw(c);
        if(crystal){
            String text=getText().toString();
            if(text.matches("[0-9.,:]+")){
                float x=getCompoundPaddingLeft()+getLayout().getLineLeft(0),y=getBaseline();
                float size=getTextSize();glyphs.reset();getPaint().getTextPath(text,0,text.length(),x,y,glyphs);
                glass.setStyle(Paint.Style.FILL);glass.setColor(Color.WHITE);
                if(art!=null){
                    frame.getLocationInWindow(origin);getLocationInWindow(here);
                    matrix.setScale(sx*1.035f/zoom,sy*1.035f/zoom);
                    matrix.postTranslate(cx+(origin[0]-here[0]-tx-cx)*1.035f/zoom,cy+(origin[1]-here[1]-ty-cy)*1.035f/zoom);
                    art.setLocalMatrix(matrix);glass.setShader(art);glass.setAlpha(255);c.drawPath(glyphs,glass);
                }
                matrix.setScale(1,size*.8f);matrix.postTranslate(0,y-size*.77f);frost.setLocalMatrix(matrix);
                glass.setShader(frost);glass.setAlpha(88);c.drawPath(glyphs,glass);
                glass.setShader(null);glass.setStyle(Paint.Style.STROKE);glass.setStrokeJoin(Paint.Join.ROUND);
                glass.setStrokeWidth(size*.014f);glass.setColor(0x92202b40);c.drawPath(glyphs,glass);
                glass.setStrokeWidth(size*.007f);glass.setColor(0xeeffffff);c.translate(0,-size*.006f);c.drawPath(glyphs,glass);
            }
        }
        c.restoreToCount(save);
    }
}
