package com.dctimer.activity;

import android.content.Context;
import android.graphics.*;
import java.io.*;

// Copyright 2025 Kyant, Apache-2.0. Lens.kt bindings ported to Android Canvas.
@android.annotation.TargetApi(33)
public final class KyantTabs {
    private final RuntimeShader shader;
    private BitmapShader input;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    public KyantTabs(Context context, Bitmap bitmap)throws IOException{
        try(InputStream in=context.getAssets().open("kyant_tabs.agsl")){
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;
            while((n=in.read(buf))!=-1)bytes.write(buf,0,n);
            shader=new RuntimeShader(bytes.toString("UTF-8"));
        }
        setSource(bitmap);
        shader.setFloatUniform("depthEffect",0f);
        shader.setFloatUniform("chromaticAberration",1f);
        paint.setShader(shader);
    }
    public void setSource(Bitmap bitmap){
        input=new BitmapShader(bitmap,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
        input.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
        shader.setInputShader("content",input);
    }
    public void draw(Canvas canvas,RectF area,float radius,float dp,float progress,int strength){
        shader.setFloatUniform("size",area.width(),area.height());
        shader.setFloatUniform("offset",-area.left,-area.top);
        shader.setFloatUniform("cornerRadii",radius,radius,radius,radius);
        shader.setFloatUniform("refractionHeight",Math.min(radius*.85f,15*dp*progress));
        shader.setFloatUniform("refractionAmount",-Math.min(radius*.94f,21*dp*progress*strength/87f));
        paint.setAlpha(Math.round(255*progress));
        canvas.drawRoundRect(area,radius,radius,paint);
    }
}
