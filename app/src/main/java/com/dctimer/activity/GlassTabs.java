package com.dctimer.activity;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.widget.RadioGroup;

// Copyright 2025 Kyant, Apache-2.0. LiquidBottomTabs.kt adapted to Views.
public final class GlassTabs extends RadioGroup {
    private final RectF pill=new RectF();
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private Bitmap icons;
    private Bitmap sourcePlate;
    private int sourceChecked;
    private KyantTabs lens;
    private boolean failed;
    private final Path mask=new Path();
    private final float[] vertices=new float[33*13*2];
    private final Matrix transform=new Matrix();
    private final Shader reflection=new RadialGradient(0,0,1,0xbbffffff,0x00ffffff,Shader.TileMode.CLAMP);
    private void mesh(Canvas canvas,float radius,float amount){
        int k=0;
        for(int j=0;j<=12;j++)for(int i=0;i<=32;i++){
            float x=i*getWidth()/32f,y=j*getHeight()/12f;
            float dx=x-pill.centerX(),dy=y-pill.centerY();
            float q=(dx*dx)/(pill.width()*pill.width()*.25f)+(dy*dy)/(radius*radius);
            float factor=amount*.34f*Math.max(0,1-q);
            vertices[k++]=x+dx*factor;vertices[k++]=y+dy*factor;
        }
        mask.reset();mask.addRoundRect(pill,radius,radius,Path.Direction.CW);
        int save=canvas.save();
        try{
            canvas.clipPath(mask);paint.setAlpha((int)(255*amount));
            canvas.drawBitmapMesh(icons,32,12,vertices,0,null,0,paint);
        }finally{canvas.restoreToCount(save);}
    }
    public GlassTabs(Context context,AttributeSet attrs){super(context,attrs);}

    private void clearSource(){sourcePlate=icons=null;lens=null;failed=false;}
    void invalidateGlyphs(){sourcePlate=null;failed=false;invalidate();}
    @Override protected void onDetachedFromWindow(){clearSource();super.onDetachedFromWindow();}
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
        super.onLayout(changed,l,t,r,b);
        if(changed)invalidateGlyphs();
    }

    // The moving lens reads a completed image. Its position, stretch and glint
    // are shader/mesh inputs, never reasons to overwrite an in-flight texture.
    private boolean prepareSource(LiquidPanel v,Canvas output){
        Bitmap plate=v.tabPlate();
        if(plate==null || plate.getWidth()!=getWidth() || plate.getHeight()!=getHeight())return false;
        int checked=getCheckedRadioButtonId();
        if(plate==sourcePlate && checked==sourceChecked && icons!=null)return true;
        Bitmap next=Bitmap.createBitmap(getWidth(),getHeight(),Bitmap.Config.ARGB_8888);
        Canvas capture=new Canvas(next);
        capture.drawColor(v.dark?0xff232731:0xffedf4fa);
        capture.drawBitmap(plate,0,0,null);
        for(int i=0;i<getChildCount();i++){
            android.widget.TextView child=(android.widget.TextView)getChildAt(i);
            android.graphics.drawable.Drawable glyph=child.getCompoundDrawables()[1];
            if(glyph==null||glyph.getBounds().isEmpty())return false;
            int save=capture.save();
            capture.translate(child.getLeft(),child.getTop());
            if(child.length()>0){
                // Bottom placement includes the accessibility-visible caption.
                child.draw(capture);
            }else{
                capture.translate(child.getWidth()*.5f,child.getPaddingTop()+glyph.getBounds().height()*.5f);
                capture.scale(1.17f,1.17f);
                capture.translate(-glyph.getBounds().exactCenterX(),-glyph.getBounds().exactCenterY());
                glyph.draw(capture);
            }
            capture.restoreToCount(save);
        }
        KyantTabs nextLens=lens;
        if(android.os.Build.VERSION.SDK_INT>=33 && output.isHardwareAccelerated()){
            try{
                if(nextLens==null)nextLens=new KyantTabs(getContext(),next);
                else nextLens.setSource(next);
            }catch(Exception ignored){nextLens=null;}
        }else nextLens=null;
        icons=next;lens=nextLens;sourcePlate=plate;sourceChecked=checked;
        return true;
    }

    @Override protected void dispatchDraw(Canvas canvas){
        if(!(getBackground() instanceof LiquidPanel)||getChildCount()!=3||getWidth()<2||getHeight()<2){
            if(icons!=null)clearSource();
            super.dispatchDraw(canvas);return;
        }
        LiquidPanel v=(LiquidPanel)getBackground();
        float dp=v.dp,progress=v.press,slot=getWidth()/3f;
        float first=getChildAt(0).getLeft()+getChildAt(0).getWidth()*.5f;
        float step=getChildAt(1).getLeft()-getChildAt(0).getLeft();
        float velocity=Math.min(.2f,v.stretch*.45f);
        float sx=(1+progress*(78f/56f-1))/(1-velocity);
        float sy=(1+progress*(78f/56f-1))*(1-velocity/3);
        float hw=Math.min(getWidth()*.45f,(slot-8*dp)*sx*.5f);
        float hh=Math.min(getHeight()*.49f,(getHeight()-18*dp)*sy*.5f);
        if(hw<1||hh<1){super.dispatchDraw(canvas);return;}
        float x=Math.max(hw,Math.min(getWidth()-hw,first+step*v.selected)),y=getHeight()*.5f;
        pill.set(x-hw,y-hh,x+hw,y+hh);
        float radius=Math.min(hw,hh);
        paint.setColor(v.dark?0xff578ac2:Color.WHITE);
        paint.setShader(null);paint.setStyle(Paint.Style.FILL);
        paint.setAlpha(Math.round((v.dark?104:178)*(1-progress)+12*progress));
        canvas.drawRoundRect(pill,radius,radius,paint);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(.65f*dp);
        paint.setColor(v.dark?0x50d9efff:0xaeffffff);canvas.drawRoundRect(pill,radius,radius,paint);
        paint.setStyle(Paint.Style.FILL);
        // The actual RadioButtons are always visible. No sampled surface at rest.
        super.dispatchDraw(canvas);
        if(progress<.01f||v.lightweight||v.lens<=0)return;
        if(!failed){
            try{
                if(!prepareSource(v,canvas))return;
                if(lens!=null && canvas.isHardwareAccelerated()){
                    try{lens.draw(canvas,pill,radius,dp,progress,v.lens);}catch(Exception ignored){lens=null;}
                }
                if(lens==null || !canvas.isHardwareAccelerated())mesh(canvas,radius,progress);
            }catch(RuntimeException|OutOfMemoryError ex){failed=true;android.util.Log.w("GlassTabs","Live row retained",ex);}
        }
        transform.setScale(hw*.91f,hh*.62f);transform.postTranslate(pill.left+v.glint*pill.width(),pill.top);
        reflection.setLocalMatrix(transform);paint.setShader(reflection);paint.setAlpha((int)(215*progress));
        canvas.drawRoundRect(pill,radius,radius,paint);paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp);
        paint.setColor(Color.WHITE);paint.setAlpha((int)(190*progress));
        canvas.drawRoundRect(pill,radius,radius,paint);paint.setStyle(Paint.Style.FILL);
    }
}
