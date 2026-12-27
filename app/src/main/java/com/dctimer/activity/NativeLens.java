package com.dctimer.activity;

import android.graphics.*;
import java.io.*;

/** Java Canvas adapter for QWEA0/Liquid-Glass-Android GlassLensRenderer.LENS_AGSL (MIT). */
@android.annotation.TargetApi(33)
final class NativeLens {
    private static String source;
    private final RuntimeShader sh;
    private final BitmapShader input;
    private final Matrix map=new Matrix();
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    NativeLens(LiquidPanel v) throws IOException {
        if(source==null){
            try(InputStream in=v.host.getContext().getAssets().open("glow_lens.agsl")){
                ByteArrayOutputStream out=new ByteArrayOutputStream();
                byte[] b=new byte[4096]; int n;
                while((n=in.read(b))!=-1)out.write(b,0,n);
                source=out.toString("UTF-8");
            }
        }
        sh=new RuntimeShader(source);
        input=new BitmapShader(v.scene.sharp,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
        input.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
        sh.setFloatUniform("margin",0f);
        sh.setFloatUniform("shape2",0f,0f,0f,0f);
        sh.setFloatUniform("radius2",0f);
        sh.setFloatUniform("blendK",0f);
        sh.setFloatUniform("falloff",0f);
        sh.setFloatUniform("refractDir",-1f);
        sh.setFloatUniform("adaptiveTint",0f);
        sh.setFloatUniform("glassTint",0f,0f,0f,0f);
        sh.setFloatUniform("dimAmount",v.dark?(v.clear?.045f:.14f):0f);
        sh.setFloatUniform("satFactor",v.clear?1.10f:1.22f);
        paint.setShader(sh);
    }
    void draw(LiquidPanel v,Canvas c,RectF a,float r){
        float scale=v.lastScale,dp=v.dp,x=a.centerX(),y=a.centerY(),w=a.width()/2,h=a.height()/2;
        float press=0f,light=.22f;
        float left=-v.lastX/scale,top=-v.lastY/scale;
        map.setScale(1/(scale*v.scene.sx),1/(scale*v.scene.sy));
        map.postTranslate(left,top);input.setLocalMatrix(map);
        sh.setInputShader("content",input);
        sh.setFloatUniform("sampleLo",left,top);
        sh.setFloatUniform("sampleHi",left+v.scene.w/(scale*v.scene.sx),top+v.scene.h/(scale*v.scene.sy));
        sh.setFloatUniform("viewSize",(float)v.getBounds().width(),(float)v.getBounds().height());
        sh.setFloatUniform("shape1",x,y,w,h);
        sh.setFloatUniform("shape1L",x,y,w,h);
        sh.setFloatUniform("radii1",r,r,r,r);
        sh.setFloatUniform("rimSoft",.45f*dp);
        sh.setFloatUniform("bevel",Math.min(r*.88f,dp*10));
        sh.setFloatUniform("refractPx",Math.min(r*1.15f,dp*15)*v.lens/100f);
        sh.setFloatUniform("dispersion",.078f);
        double angle=(light-.5)*2.6;
        sh.setFloatUniform("lightDir",(float)Math.sin(angle),-(float)Math.cos(angle));
        sh.setFloatUniform("specStrength",v.clear?1.14f:.92f);
        sh.setFloatUniform("rimBandMax",Math.min(r*.32f,4*dp));
        float tint=v.tint*(v.clear?.0014f:.007f);
        if(v.dark)sh.setFloatUniform("tintColor",.06f,.12f,.19f,tint);
        else sh.setFloatUniform("tintColor",.92f,.97f,1f,tint);
        sh.setFloatUniform("press",press);
        sh.setFloatUniform("touchPos",a.left+light*a.width(),y);
        sh.setFloatUniform("touchAmp",press*.85f);
        paint.setAlpha(v.alpha);
        c.drawRect(a.left-1,a.top-1,a.right+1,a.bottom+1,paint);
    }
}
