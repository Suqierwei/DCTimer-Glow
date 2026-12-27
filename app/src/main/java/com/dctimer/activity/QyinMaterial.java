package com.dctimer.activity;

import android.graphics.*;
import android.view.View;
import com.qyin.liquidglass.GlassLens;
import com.qyin.liquidglass.GlassStyle;

/** Paint-only integration. Existing Views keep their semantics and event handlers. */
final class QyinMaterial {
    private final View host;
    private final GlassLens lens=new GlassLens();
    private final GlassStyle style=new GlassStyle();
    private final Paint bitmapPaint=new Paint(3);
    private final int[] here=new int[2],there=new int[2];
    private final RectF target=new RectF();
    private final Matrix transform=new Matrix();
    private final Shader edge=new LinearGradient(0,0,1,1,
            new int[]{0x95ffffff,0x16ffffff,0x19213546,0x55ffffff},
            new float[]{0,.27f,.72f,1},Shader.TileMode.CLAMP);
    private Bitmap source;
    private View origin;
    private boolean failed;
    private final GlassLens.Backdrop backdrop=this::drawBackdrop;
    private void drawBackdrop(Canvas c){
        host.getLocationOnScreen(here);origin.getLocationOnScreen(there);
        target.set(there[0]-here[0],there[1]-here[1],
                there[0]-here[0]+origin.getWidth(),there[1]-here[1]+origin.getHeight());
        c.drawBitmap(source,null,target,bitmapPaint);
    }
    QyinMaterial(View view){host=view;}
    void draw(Canvas canvas,RectF box,float radius,Bitmap image,View frame,
              boolean dark,int tint,int refraction,int blur,boolean reading,float pressure){
        float dp=host.getResources().getDisplayMetrics().density;
        source=image;origin=frame;
        style.material=Math.min(1,Math.max(0,blur/100f));
        style.clarity=GlassControls.clear(host)?1:0;style.smoothing=1;
        style.reflection=GlassStyle.Reflection.SOFT;
        style.foreground=dark?Color.WHITE:0xff172033;
        style.refraction=Math.max(0,refraction/100f);
        style.opacity=Math.max(0,Math.min(1,tint/100f));
        style.radius(radius/dp);
        style.glint=false;
        style.contentMotion=GlassStyle.ContentMotion.FIXED;
        // A fixed label guard becomes a second, conspicuous rectangle over photos.
        style.clearReadZone();
        style.quality=host.getContext().getSharedPreferences("dctimer",0).getInt("liquid.mode",0)==3
                ?GlassStyle.Quality.LIGHT:reading?GlassStyle.Quality.STANDARD:GlassStyle.Quality.AUTO;
        if(android.os.Build.VERSION.SDK_INT>=17 && host.getDisplay()!=null)
            lens.refreshRate(host.getDisplay().getRefreshRate());
        lens.frameTime(host.getDrawingTime()*1000000L);
        boolean available=image!=null && !image.isRecycled() && frame!=null;
        if(!failed){
            try{
                lens.draw(canvas,box.centerX(),box.centerY(),box.width(),box.height(),1,1,
                        pressure,0,0,0,GlassLens.PANEL,style,dp,available?backdrop:null);
                if(reading){
                    bitmapPaint.setColor(dark?0x4c091225:0x4affffff);
                    canvas.drawRoundRect(box,radius,radius,bitmapPaint);
                    bitmapPaint.setColor(Color.WHITE);
                }
                return;
            }catch(RuntimeException|OutOfMemoryError error){
                failed=true;lens.release();
                android.util.Log.w("GlowQyin","Using layered material",error);
            }
        }
        // Keep the foreground and original touch behaviour usable if sampling is unavailable.
        bitmapPaint.setShader(null);bitmapPaint.setStyle(Paint.Style.FILL);
        bitmapPaint.setColor(dark?0x99202a38:0xb8f6faff);
        canvas.drawRoundRect(box,radius,radius,bitmapPaint);
        transform.setScale(box.width(),box.height());transform.postTranslate(box.left,box.top);
        edge.setLocalMatrix(transform);bitmapPaint.setShader(edge);
        bitmapPaint.setStyle(Paint.Style.STROKE);bitmapPaint.setStrokeWidth(dp*.8f);
        canvas.drawRoundRect(box,radius,radius,bitmapPaint);bitmapPaint.setShader(null);
        bitmapPaint.setStyle(Paint.Style.FILL);bitmapPaint.setColor(Color.WHITE);
    }
}
