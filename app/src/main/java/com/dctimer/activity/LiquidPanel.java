package com.dctimer.activity;

import android.animation.ValueAnimator;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.RadioGroup;

/** Only the navigation buttons handle dragging. Timer and preview never participate. */
final class LiquidPanel extends Drawable {
    static final int STATS=0, TABS=1, SELECTOR=2, BAR=3, SAMPLE=4;
    static final class Scene {
        final int[] rgb;
        final Bitmap sharp;
        private Bitmap sheet;
        Bitmap sheet(){
            if(sheet==null)sheet=Bitmap.createBitmap(rgb,w,h,Bitmap.Config.ARGB_8888);
            return sheet;
        }
        final int w,h;
        final float sx,sy;
        private final int frameWidth,frameHeight,artWidth,artHeight,blurDp,preset;
        private final Drawable background;
        private final boolean night;
        private static int visiblePreset(View art){
            return art.getVisibility()==View.VISIBLE?com.dctimer.glow.GlowSet.active().id:-1;
        }
        boolean matches(View frame,View art,int blur){
            return frameWidth==frame.getWidth() && frameHeight==frame.getHeight() && blur==blurDp
                    && frame.getBackground()==background && night==ListGlass.night(frame)
                    && preset==visiblePreset(art) && artWidth==art.getWidth() && artHeight==art.getHeight();
        }
        Scene(View frame, View art, int blur) {
            int fw=frame.getWidth(), fh=frame.getHeight();
            frameWidth=fw;frameHeight=fh;blurDp=blur;background=frame.getBackground();
            artWidth=art.getWidth();artHeight=art.getHeight();preset=visiblePreset(art);night=ListGlass.night(frame);
            float unit=Math.max(1f,Math.max(fw,fh)/1152f);
            w=Math.max(1,Math.round(fw/unit)); h=Math.max(1,Math.round(fh/unit));sx=(float)w/fw;sy=(float)h/fh;
            Bitmap small=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
            Canvas canvas=new Canvas(small);canvas.scale(sx,sy);
            // Transparent pixels and a zero blur must not expose content beneath a sheet.
            canvas.drawColor(ListGlass.night(frame)?0xff171d29:0xfff6f9fe);
            if(frame.getBackground()!=null) frame.getBackground().draw(canvas);
            if(art.getVisibility()==View.VISIBLE){canvas.translate(art.getX(),art.getY());art.draw(canvas);}
            rgb=new int[w*h];small.getPixels(rgb,0,w,0,0,w,h);sharp=small;
            if(blur>0){int[] tmp=new int[rgb.length];int r=Math.max(1,Math.round(blur*frame.getResources().getDisplayMetrics().density/unit*.55f));
                for(int i=0;i<2;i++){box(rgb,tmp,w,h,r);box(tmp,rgb,h,w,r);}}
        }
        // Sliding box filter, transpose on write for the second axis.
        static void box(int[] src,int[] dst,int width,int height,int radius){
            int n=2*radius+1;
            for(int y=0;y<height;y++){
                int r=0,g=0,b=0,base=y*width;
                for(int x=-radius;x<width+radius;x++){
                    int v=src[base+Math.max(0,Math.min(width-1,x))];r+=v>>16&255;g+=v>>8&255;b+=v&255;
                    if(x<radius)continue;
                    dst[(x-radius)*height+y]=0xff000000|(r/n<<16)|(g/n<<8)|b/n;
                    v=src[base+Math.max(0,x-2*radius)];r-=v>>16&255;g-=v>>8&255;b-=v&255;
                }
            }
        }
        int color(float x,float y){return rgb[Math.max(0,Math.min(h-1,(int)(y*sy)))*w+Math.max(0,Math.min(w-1,(int)(x*sx)))];}
    }
    final View host,frame;
    final int kind,tint,lens;
    final boolean dark;
    final float dp;
    final RectF rect=new RectF(),pill=new RectF();
    final Paint p=new Paint(3);
    final int[] a=new int[2],b=new int[2];
    Scene scene;
    Shader texture,shine,rim;
    int lastX=Integer.MIN_VALUE,lastY,alpha=255;
    float radius,lastScale,selected;
    ValueAnimator motion;
    private final QyinMaterial qyin;
    LiquidPanel(View host,View frame,int kind,boolean dark,int tint,int lens,Scene scene){
        clear=GlassControls.clear(host);this.host=host;this.frame=frame;this.kind=kind;this.dark=dark;this.tint=tint;this.lens=lens;this.scene=scene;
        dp=host.getResources().getDisplayMetrics().density;
        qyin=new QyinMaterial(host);
        if(host instanceof RadioGroup){RadioGroup g=(RadioGroup)host; selected=Math.max(0,g.indexOfChild(g.findViewById(g.getCheckedRadioButtonId())));}
    }
    float stretch,press,glint=.24f,startX;
    boolean dragged;
    int pointer=-1;
    void select(int index){
        if(motion!=null)motion.cancel();
        if(android.os.Build.VERSION.SDK_INT>=26 && !ValueAnimator.areAnimatorsEnabled()){
            selected=index;press=stretch=0;glint=.24f;invalidateSelf();return;
        }
        float from=selected,initial=press,wide=stretch,light=glint;
        motion=ValueAnimator.ofFloat(0,1);motion.setDuration(410);
        motion.setInterpolator(new android.view.animation.LinearInterpolator());
        OvershootInterpolator spring=new OvershootInterpolator(1.55f);
        motion.addUpdateListener(v->{float t=(float)v.getAnimatedValue();
            selected=from+(index-from)*spring.getInterpolation(t);
            press=initial*(1-t)*(1-t);
            stretch=wide*(1-t)+(float)Math.sin(t*Math.PI)*(.15f+Math.min(1,Math.abs(index-from))*.24f);
            glint=light+(.24f-light)*t+.36f*(float)Math.sin(t*Math.PI);invalidateSelf();});motion.start();
    }
    void bindTabs(){
        RadioGroup group=(RadioGroup)host;
        int slop=android.view.ViewConfiguration.get(host.getContext()).getScaledTouchSlop();
        View.OnTouchListener listener=(child,e)->{
            int action=e.getActionMasked();float w=group.getWidth()/3f;if(w<=0)return false;
            if(action==android.view.MotionEvent.ACTION_DOWN){
                if(motion!=null)motion.cancel();pointer=e.getPointerId(0);startX=child.getLeft()+e.getX();
                dragged=false;press=1;stretch=.08f;glint=e.getX()/Math.max(1,child.getWidth());
                group.requestDisallowInterceptTouchEvent(true);invalidateSelf();return true;
            }
            if(pointer<0)return true;
            int id=e.findPointerIndex(pointer);
            if(action==android.view.MotionEvent.ACTION_CANCEL||id<0||action==android.view.MotionEvent.ACTION_POINTER_DOWN){
                group.requestDisallowInterceptTouchEvent(false);pointer=-1;select(Math.max(0,group.indexOfChild(group.findViewById(group.getCheckedRadioButtonId()))));return true;
            }
            float x=child.getLeft()+e.getX(id);float delta=x-startX;
            if(Math.abs(delta)>slop)dragged=true;
            boolean rtl=android.os.Build.VERSION.SDK_INT>=17&&group.getLayoutDirection()==View.LAYOUT_DIRECTION_RTL;
            if(dragged){float target=Math.max(0,Math.min(2,x/w-.5f));if(rtl)target=2-target;
                stretch=Math.min(.45f,.12f+Math.abs(target-selected)*1.6f);selected=target;
                glint=.5f+.33f*(float)Math.tanh(delta/w);invalidateSelf();}
            if(action==android.view.MotionEvent.ACTION_UP){
                group.requestDisallowInterceptTouchEvent(false);
                pointer=-1;int old=Math.max(0,group.indexOfChild(group.findViewById(group.getCheckedRadioButtonId())));
                int next=dragged?Math.round(selected):group.indexOfChild(child);
                if(e.getY() < -slop || e.getY()>child.getHeight()+slop)next=old;
                if(next!=old)group.getChildAt(next).performClick();else select(old);
            }
            return true;
        };
        for(int i=0;i<group.getChildCount();i++)group.getChildAt(i).setOnTouchListener(listener);
    }
    @Override protected void onBoundsChange(Rect bounds){texture=null;shine=null;tabPlate=null;}
    void rebuild(int x,int y,float scale){
        lastX=x;lastY=y;lastScale=scale;texture=null;
        float w=rect.width(),h=rect.height();
        shine=new LinearGradient(0,rect.top,0,rect.bottom,new int[]{0x55ffffff,0x08ffffff,0x06173550,0x1cffffff},new float[]{0,.33f,.78f,1},Shader.TileMode.CLAMP);
        rim=new LinearGradient(rect.left,rect.top,rect.right,rect.bottom,new int[]{0xfaffffff,0x42ffffff,0x99ffffff,0x22ffffff,0xc4ffffff},null,Shader.TileMode.CLAMP);
        if(scene==null)return;
        
        // Cache refraction in panel space, at most 480 samples on the longer edge.
        float step=Math.max(1,Math.max(dp*.6f,Math.max(w,h)/480f));
        int nx=Math.max(1,Math.round(w/step)),ny=Math.max(1,Math.round(h/step));int[] buffer=new int[nx*ny];
        float band=Math.min(radius,dp*10),power=lens*.009f;
        for(int j=0;j<ny;j++)for(int i=0;i<nx;i++){
            float u=(i+.5f)*w/nx,v=(j+.5f)*h/ny;
            float dx=u-Math.max(radius,Math.min(w-radius,u)),dy=v-Math.max(radius,Math.min(h-radius,v));
            float len=(float)Math.sqrt(dx*dx+dy*dy),edge=radius-len;
            float q=Math.max(0,1-Math.max(0,edge)/band);
            float shift=q*q*band*power/Math.max(.001f,len);
            float px=x+(rect.left+u-dx*shift)*scale,py=y+(rect.top+v-dy*shift)*scale;
            int color=scene.color(px,py);
            if(shift>0){float delta=shift*.13f*scale;color=0xff000000|(scene.color(px+dx*delta,py+dy*delta)&0xff0000)|(color&0xff00)|(scene.color(px-dx*delta,py-dy*delta)&255);}
            buffer[j*nx+i]=color;
        }
        Bitmap image=Bitmap.createBitmap(buffer,nx,ny,Bitmap.Config.ARGB_8888);
        texture=new BitmapShader(image,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
        Matrix m=new Matrix();m.setScale(w/nx,h/ny);m.postTranslate(rect.left,rect.top);texture.setLocalMatrix(m);
    }
    private final RectF edgeBox=new RectF();
    private final Paint edgePaint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Shader bevel=new LinearGradient(0,0,0,1,new int[]{0xcaffffff,0x44e6f8ff,0x35c1e8ff,0x76ffffff},null,Shader.TileMode.CLAMP);
    private GlassDialogBuilder.Sheet frost;
    private Shader mist;
    private void softControl(Canvas c,float radius){
        if(scene!=null){
            if(frost==null){
                frost=new GlassDialogBuilder.Sheet(host,dp,dark,true);
                Bitmap image;
                try{image=scene.sheet();}catch(OutOfMemoryError ignored){image=scene.sharp;}
                frost.bind(frame,image);
            }
            frost.drawSample(c,rect,radius,255);
        }
        // One continuous wash over the full control, with no dark inset rings.
        if(mist==null){
            int base=Math.min(228,(clear?137:159)+tint/2+(dark?26:0));
            int top=(Math.min(248,base+38)<<24)|(dark?0x263b56:0xffffff);
            int mid=(base<<24)|(dark?0x112137:0xf4faff);
            int bottom=(Math.min(240,base+12)<<24)|(dark?0x162941:0xdbefff);
            mist=new LinearGradient(0,0,0,1,new int[]{top,mid,bottom},null,Shader.TileMode.CLAMP);
        }
        local.setScale(1,rect.height());local.postTranslate(0,rect.top);mist.setLocalMatrix(local);
        edgePaint.setStyle(Paint.Style.FILL);edgePaint.setColor(Color.WHITE);edgePaint.setShader(mist);
        c.drawRoundRect(rect,radius,radius,edgePaint);finish(c,rect,radius);
    }
    private void shadow(Canvas c,RectF box,float r){
        edgePaint.setShader(null);edgePaint.setStyle(Paint.Style.STROKE);
        edgeBox.set(box);edgeBox.offset(0,dp);
        for(int i=4;i>0;i--){edgePaint.setColor(i==1?0x10202b42:0x05202b42);edgePaint.setStrokeWidth(i*dp);c.drawRoundRect(edgeBox,r,r,edgePaint);}
    }
    private void finish(Canvas c,RectF box,float r){
        local.setScale(1,box.height());local.postTranslate(0,box.top);bevel.setLocalMatrix(local);
        edgePaint.setShader(bevel);edgePaint.setColor(Color.WHITE);edgePaint.setStyle(Paint.Style.STROKE);
        edgePaint.setStrokeWidth(.8f*dp);c.drawRoundRect(box,r,r,edgePaint);
    }
    void layer(Canvas c,Shader shader,int color){p.setShader(shader);p.setColor(color);p.setAlpha(Color.alpha(color)*(kind==TABS?255:alpha)/255);c.drawRoundRect(rect,radius,radius,p);}
    // A new panel owns each new wallpaper/theme. Within that lifetime only geometry
    // can change the plate. Never clear or recycle a bitmap submitted to RenderThread.
    private Bitmap tabPlate;
    private int plateX,plateY;
    private float plateScale;
    private boolean plateFailed;
    private final Paint platePaint=new Paint(Paint.FILTER_BITMAP_FLAG);
    Bitmap tabPlate(){return tabPlate;}
    @Override public void draw(Canvas c){
        if(kind!=TABS){drawSurface(c);return;}
        Rect bounds=getBounds();
        if(bounds.isEmpty())return;
        host.getLocationInWindow(a);frame.getLocationInWindow(b);
        int x=a[0]-b[0],y=a[1]-b[1];float scale=host.getScaleX();
        if(!plateFailed && (tabPlate==null || x!=plateX || y!=plateY || scale!=plateScale)){
            try{
                Bitmap next=Bitmap.createBitmap(bounds.width(),bounds.height(),Bitmap.Config.ARGB_8888);
                Canvas localPlate=new Canvas(next);
                localPlate.translate(-bounds.left,-bounds.top);
                drawSurface(localPlate);
                tabPlate=next;plateX=x;plateY=y;plateScale=scale;
            }catch(RuntimeException|OutOfMemoryError ex){
                plateFailed=true;
                android.util.Log.w("GlowTabs","Retaining last complete plate",ex);
            }
        }
        if(tabPlate!=null){
            platePaint.setAlpha(alpha);
            c.drawBitmap(tabPlate,null,bounds,platePaint);
        }else{
            rect.set(bounds);rect.inset(3*dp,6*dp);
            if(rect.isEmpty())return;
            float r=rect.height()*.5f;
            p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(dark?0xc0212a39:0xc0edf4fa);
            c.drawRoundRect(rect,r,r,p);finish(c,rect,r);
        }
    }
    private void drawSurface(Canvas c){
        Rect bounds=getBounds();rect.set(bounds);
        if(kind==BAR){
            host.getLocationInWindow(a);frame.getLocationInWindow(b);
            lastX=a[0]-b[0];lastY=a[1]-b[1];lastScale=host.getScaleX();
            android.view.ViewGroup bar=(android.view.ViewGroup)host;
            for(int i=0;i<bar.getChildCount();i++){
                View item=bar.getChildAt(i);
                if(item instanceof RadioGroup || item.getVisibility()!=View.VISIBLE || item.getWidth()<dp*22)continue;
                float rr=Math.min(item.getWidth()/2f-2*dp,bounds.height()/2f-6*dp);
                if(rr<=0)continue;
                rect.set(item.getLeft()+2*dp,bounds.centerY()-rr,item.getRight()-2*dp,bounds.centerY()+rr);
                softControl(c,rr);
            }
            return;
        }
        float vertical=(kind==TABS?6:kind==SELECTOR?4:3)*dp;
        float side=(kind==BAR?5:kind==TABS?3:1)*dp;
        if(kind==SELECTOR && host instanceof android.widget.TextView){android.widget.TextView t=(android.widget.TextView)host;side=Math.max(side,(bounds.width()-t.getPaint().measureText(t.getText().toString())-38*dp)/2);}
        rect.inset(side,vertical);if(rect.width()<2||rect.height()<2)return;
        radius=Math.min(Math.min(rect.width(),rect.height())/2,(kind==STATS?19:32)*dp);
        if(kind==TABS || kind==SELECTOR){softControl(c,radius);return;}
        host.getLocationInWindow(a);frame.getLocationInWindow(b);int x=a[0]-b[0],y=a[1]-b[1];float scale=host.getScaleX();
        if(clear){
            lastX=x;lastY=y;lastScale=scale;
            qyin.draw(c,rect,radius,scene==null?null:scene.sharp,frame,dark,tint,lens,
                    host.getContext().getSharedPreferences("dctimer",0).getInt("liquid.blur",5),kind==STATS,0);
            return;
        }
        if(shine==null||lastX!=x||lastY!=y||lastScale!=scale||oldWidth!=rect.width()){
            oldWidth=rect.width();rebuild(x,y,scale);
        }
        p.setStyle(Paint.Style.FILL);
        shadow(c,rect,radius);
        if(kind!=TABS && renderNative(c,rect,radius)){
            if(texture!=null)layer(c,texture,0xaaffffff);
            layer(c,null,((kind==STATS?Math.max(130,tint*2):tint)<<24)|(dark?0x131621:0xf5f9ff));
            finish(c,rect,radius);return;
        }
        if(texture!=null)layer(c,texture,Color.WHITE);
        int opacity=Math.min(245,Math.max(32,(tint+(kind==STATS?9:0))*255/100));
        layer(c,null,(opacity<<24)|(dark?0x181922:0xf6f6f9));layer(c,shine,Color.WHITE);
        p.setShader(null);
        finish(c,rect,radius);
    }
    boolean lightweight,clear;
    final Matrix local=new Matrix();
    private NativeLens nativeLens;
    private boolean failed;
    private boolean renderNative(Canvas c,RectF area,float corner){
        if(android.os.Build.VERSION.SDK_INT<33 || scene==null || !c.isHardwareAccelerated() || failed || lens<=0 || lastScale<=0)return false;
        try {
            if(nativeLens==null)nativeLens=new NativeLens(this);
            nativeLens.draw(this,c,area,corner);
            return true;
        }catch(Exception ex){
            failed=true;android.util.Log.w("GlowLens","Using compatibility renderer",ex);return false;
        }
    }
    float oldWidth;
    @Override public void setAlpha(int value){alpha=value;invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){p.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
