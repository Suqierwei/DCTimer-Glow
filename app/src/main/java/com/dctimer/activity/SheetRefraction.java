package com.dctimer.activity;

import android.graphics.*;

/** Large surfaces use the existing wallpaper shader directly, with no extra full-size bitmap. */
@android.annotation.TargetApi(33)
final class SheetRefraction {
    private final RuntimeShader shader=new RuntimeShader(
        "uniform shader wallpaper; uniform float4 box; uniform float3 lens;\n"+
        "half4 main(float2 p){\n"+
        " float2 z=p-box.xy; float2 q=abs(z)-box.zw+lens.x;\n"+
        " float2 v=max(q,float2(0.)); float d=lens.x-length(v)-min(max(q.x,q.y),0.);\n"+
        " float2 n=length(v)>0.001?v/max(length(v),0.001):(q.x>q.y?float2(1.,0.):float2(0.,1.));\n"+
        " float k=1.-smoothstep(0.,lens.y,d);\n"+
        " return wallpaper.eval(p-sign(z)*n*k*k*lens.z); }");
    Shader bind(BitmapShader sample,RectF area,float corner,float dp,float bend){
        sample.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
        shader.setInputShader("wallpaper",sample);
        shader.setFloatUniform("box",area.centerX(),area.centerY(),area.width()/2,area.height()/2);
        shader.setFloatUniform("lens",corner,12*dp,9*dp*bend);
        return shader;
    }
}
