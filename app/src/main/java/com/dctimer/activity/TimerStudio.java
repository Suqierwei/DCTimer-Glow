package com.dctimer.activity;

import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.*;
import android.text.*;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.*;
import android.widget.*;
import com.dctimer.APP;
import com.dctimer.R;
import com.dctimer.view.GlowDigits;
import com.dctimer.view.SmartCubeImageView;
import com.dctimer.util.CapShape;
import com.dctimer.model.ScramblePlayback;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.SystemClock;
import scrambler.Scrambler;
import java.util.regex.*;

final class TimerStudio {
    static final int ID=0x260012;
    final Activity a;
    final SharedPreferences prefs;
    final RelativeLayout page;
    final View[] parts;
    final Runnable refresh;
    final float[] values=new float[16];
    final int slop;
    String key;
    int selected;
    FrameLayout overlay;
    boolean consumed;
    float startX,startY;
    int step;
    String pending;
    TimerStudio(Activity activity, SharedPreferences sp, View root, View digits, View formula, View stats, View cube, Runnable look){
        a=activity;prefs=sp;page=(RelativeLayout)root;parts=new View[]{digits,formula,stats,cube};refresh=look;
        slop=ViewConfiguration.get(a).getScaledTouchSlop();
        View.OnLayoutChangeListener listener=(v,l,t,r,b,ol,ot,or,ob)->apply();
        page.addOnLayoutChangeListener(listener);
        for(View part:parts)part.addOnLayoutChangeListener(listener);
        page.post(this::apply);
    }
    boolean glass(){return prefs.getBoolean("studio.glass",true);}
    void defaults(){for(int i=0;i<16;i++) values[i]=i<12?(i%3==2?1:0):(i<14?0:1);}
    float clamp(float n,float lo,float hi){return Math.max(lo,Math.min(hi,n));}
    void apply(){
        int w=page.getWidth(),h=page.getHeight();if(w==0||h==0)return;
        String k=w>h?"studio.w.":"studio.h.";
        if(!k.equals(key)){
            key=k;defaults();for(int i=0;i<16;i++)values[i]=prefs.getFloat(key+i,values[i]);
        }
        ((GlowDigits)parts[0]).place(w*values[0],h*values[1],values[2]);
        for(int i=1;i<4;i++){
            View v=parts[i];float s=values[3*i+2];
            float mx=v.getWidth()*(1-s)/2,my=v.getHeight()*(1-s)/2;
            v.setScaleX(s);v.setScaleY(s);
            v.setTranslationX(clamp(w*values[3*i],-v.getLeft()-mx,w-v.getRight()+mx));
            v.setTranslationY(clamp(h*values[3*i+1],-v.getTop()-my,h-v.getBottom()+my));
        }
        if(overlay!=null)overlay.invalidate();
    }
    Button button(LinearLayout row,String label,Runnable click){
        Button b=new Button(a);b.setAllCaps(false);b.setTextSize(13);b.setMinWidth(0);b.setPadding(0,0,0,0);b.setText(label);
        b.setOnClickListener(v->click.run());row.addView(b,new LinearLayout.LayoutParams(0,-2,1));return b;
    }
    LinearLayout row(LinearLayout panel){LinearLayout line=new LinearLayout(a);panel.addView(line,new LinearLayout.LayoutParams(-1,-2));return line;}
    void closeEditor(boolean save,boolean glass){
        if(save){SharedPreferences.Editor e=prefs.edit().putBoolean("studio.glass",glass);for(int i=0;i<16;i++)e.putFloat(key+i,values[i]);e.apply();}
        page.removeView(overlay);overlay=null;key=null;refresh.run();apply();
    }
    void edit(){
        if(overlay!=null)return;apply();selected=0;
        overlay=new FrameLayout(a){
            final Paint paint=new Paint(1);
            float x,y,bx,by;
            @Override protected void onDraw(Canvas c){
                if(selected!=4)return;
                RectF r=new RectF(values[12]*getWidth(),values[13]*getHeight(),values[14]*getWidth(),values[15]*getHeight());
                paint.setStyle(Paint.Style.FILL);paint.setColor(0x4200c79a);c.drawRect(r,paint);
                paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(5);paint.setColor(0xff008a79);c.drawRect(r,paint);
            }
            @Override public boolean onTouchEvent(MotionEvent e){
                float u=e.getX()/getWidth(),v=e.getY()/getHeight();int j=selected*3;
                if(e.getActionMasked()==0){x=u;y=v;bx=values[j];by=values[j+1];}
                if(e.getActionMasked()==2){
                    if(selected==4){if(Math.abs(x-u)>.1f && Math.abs(y-v)>.07f){values[12]=clamp(Math.min(x,u),0,1);values[13]=clamp(Math.min(y,v),0,1);values[14]=clamp(Math.max(x,u),0,1);values[15]=clamp(Math.max(y,v),0,1);}}
                    else {values[j]=clamp(bx+u-x,-1,1);values[j+1]=clamp(by+v-y,-1,1);}apply();
                }return true;
            }
        };
        overlay.setWillNotDraw(false);overlay.setBackgroundColor(0x16000000);
        LinearLayout panel=new LinearLayout(a);panel.setOrientation(1);panel.setBackgroundColor(0xf0e3f3f1);
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);overlay.addView(panel,lp);
        String[] names=a.getResources().getStringArray(R.array.studio_parts);
        LinearLayout line=row(panel);Button[] tabs=new Button[5];
        for(int i=0;i<5;i++){int id=i;tabs[i]=button(line,names[i],()->{selected=id;for(int n=0;n<5;n++)tabs[n].setAlpha(n==id?1f:.62f);overlay.invalidate();});}
        LinearLayout tools=row(panel);
        for(int sign:new int[]{-1,1})button(tools,sign<0?"−":"+",()->{if(selected<4){int j=3*selected+2;values[j]=clamp(values[j]+sign*.05f,.55f,selected==1?1f:1.65f);apply();}});
        button(tools,"↕",()->{lp.gravity=lp.gravity==Gravity.TOP?Gravity.BOTTOM:Gravity.TOP;panel.setLayoutParams(lp);});
        CheckBox glassBox=new CheckBox(a);glassBox.setText(R.string.studio_glass);glassBox.setTextColor(0xff184747);glassBox.setChecked(glass());tools.addView(glassBox);
        LinearLayout end=row(panel);button(end,a.getString(android.R.string.cancel),()->closeEditor(false,false));
        button(end,a.getString(R.string.studio_reset),()->{defaults();apply();});
        button(end,a.getString(android.R.string.ok),()->closeEditor(true,glassBox.isChecked()));
        page.addView(overlay,new RelativeLayout.LayoutParams(-1,-1));tabs[0].performClick();
        Toast.makeText(a,R.string.studio_help,Toast.LENGTH_LONG).show();
    }
    int token(MotionEvent e,String text){
        TextView v=(TextView)parts[1];Layout l=v.getLayout();if(l==null||!v.isShown()||v.getAlpha()==0)return -1;
        float x=(e.getX()-v.getX()-v.getPivotX())/v.getScaleX()+v.getPivotX()-v.getTotalPaddingLeft();
        float y=(e.getY()-v.getY()-v.getPivotY())/v.getScaleY()+v.getPivotY()-v.getTotalPaddingTop();
        if(y<0||y>=l.getHeight())return -1;int line=l.getLineForVertical((int)y);
        if(x<l.getLineLeft(line)||x>l.getLineRight(line))return -1;
        Matcher m=Pattern.compile("\\S+").matcher(v.getText());int i=0;String[] seq=text.trim().split("\\s+");
        while(m.find()&&i<seq.length){if(!seq[i++].equals(m.group()))break;
            if(l.getLineForOffset(m.start())==line){float left=l.getPrimaryHorizontal(m.start());if(x>=left&&x<=left+v.getPaint().measureText(m.group()))return i;}}
        return -1;
    }
    boolean filter(MotionEvent e,Scrambler scr,boolean idle,boolean touch){
        int act=e.getActionMasked();if(act==0){consumed=false;pending=null;
            if(!idle||overlay!=null)return false;
            startX=e.getX();startY=e.getY();
            if(scr!=null && parts[3].isShown() && ((SmartCubeImageView)parts[3]).isScrambleMode() && scr.getImageType()==3){
                String text=scr.getDisplayScramble();if(text!=null&&(step=token(e,text))>0){pending=text;consumed=true;}
            }
            float x=startX/page.getWidth(),y=startY/page.getHeight();
            if(touch&&(x<values[12]||x>values[14]||y<values[13]||y>values[15])) consumed=true;
        }
        if(!consumed)return false;
        if(Math.hypot(e.getX()-startX,e.getY()-startY)>slop||act==5)pending=null;
        if(act==1||act==3){consumed=false;if(act==1&&idle&&pending!=null&&scr!=null&&pending.equals(scr.getDisplayScramble()))preview(scr,step);pending=null;}
        return true;
    }
    void preview(Scrambler scr,int index){
        if(scr==null||scr.getDisplayCubeStateFor3D()==null||a.isFinishing())return;
        if(review==null)review=new Review(scr.getDisplayScramble().trim().split("\\s+"),index);
    }
    private Review review;
    void pauseReview(){if(review!=null)review.pause();}
    void dismissReview(){if(review!=null){review.pause();review.dialog.dismiss();review=null;}}

    final class Review implements Runnable {
        final Dialog dialog = new Dialog(a);
        final SmartCubeImageView cube = new SmartCubeImageView(a);
        final Net net = new Net();
        final FrameLayout stage = new FrameLayout(a);
        final ScrollView scroll = new ScrollView(a);
        final TextView text = new TextView(a), count = new TextView(a);
        final SeekBar seek = new com.dctimer.widget.LiquidSeekBar(a);
        final LinearLayout header = new LinearLayout(a), controls = new LinearLayout(a), tools = new LinearLayout(a);
        final ScramblePlayback clock;
        final int[] offsets;
        final Button previous, play, next, speed, mode;
        final float[] speeds = {.5f, .75f, 1, 1.5f, 2};
        final String[] labels = {"0.5×", "0.75×", "1×", "1.5×", "2×"};
        int rate = 2, shown = -1, playLabel;
        boolean flat, pinching, interacted;
        final android.text.style.BackgroundColorSpan marker = new android.text.style.BackgroundColorSpan(0xff007d71);
        long lastFrame;
        final Runnable follow = this::reveal;

        Review(String[] sequence, int start) {
            clock = new ScramblePlayback(sequence, APP.cubeOrientation, start);
            offsets = new int[sequence.length + 1];
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            speed = key(header, labels[rate], R.string.review_speed, 1, this::changeSpeed);
            count.setGravity(Gravity.CENTER);
            count.setTextSize(17);
            count.setTextColor(0xff153c45);
            header.addView(count, new LinearLayout.LayoutParams(0,-1,2));
            key(header, "×", R.string.review_close, 1, dialog::dismiss).setTextSize(22);

            text.setTextSize(17);
            text.setTextColor(0xff1c3945);
            text.setGravity(Gravity.CENTER);
            text.setMovementMethod(LinkMovementMethod.getInstance());
            text.setLineSpacing(dp(3), 1.1f);
            text.setPadding(dp(4),dp(5),dp(4),dp(5));
            SpannableStringBuilder formula = new SpannableStringBuilder();
            for (int i = 0; i < sequence.length; i++) {
                final int id = i + 1;
                if (i != 0) formula.append("  ");
                offsets[id] = formula.length();
                formula.append(sequence[i]);
                formula.setSpan(new ClickableSpan() {
                    @Override public void onClick(View v) { jump(id); }
                    @Override public void updateDrawState(TextPaint p) {
                        p.setColor(id == shown ? Color.WHITE : id < shown ? 0xff54747c : 0xff123344);
                    }
                }, offsets[id], formula.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            text.setText(formula, TextView.BufferType.SPANNABLE);
            scroll.addView(text);
            scroll.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> reveal());

            stage.addView(cube, new FrameLayout.LayoutParams(-1,-1));
            stage.addView(net, new FrameLayout.LayoutParams(-1,-1));
            net.setVisibility(View.GONE);
            ScaleGestureDetector pinch = new ScaleGestureDetector(a, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override public boolean onScale(ScaleGestureDetector g) {zoom(g.getScaleFactor());return true;}
            });
            View.OnTouchListener listener = (v,e) -> {
                int action = e.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) pinching = false;
                if (e.getPointerCount() > 1 && !pinching) {
                    pinching = true;
                    MotionEvent cancel = MotionEvent.obtain(e);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                    v.onTouchEvent(cancel);
                    cancel.recycle();
                }
                pinch.onTouchEvent(e);
                return pinching;
            };
            cube.setOnTouchListener(listener);
            net.setOnTouchListener(listener);
            net.setClickable(true);
            seek.setMax(sequence.length);
            seek.setContentDescription(a.getString(R.string.review_progress));
            seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s,int p,boolean user){if(user)jump(p);}
                public void onStartTrackingTouch(SeekBar s){jump(s.getProgress());}
                public void onStopTrackingTouch(SeekBar s){}
            });
            previous = key(controls,"◀", R.string.review_prev,1,()->step(-1));
            play = key(controls,"", R.string.review_play,2,this::toggle);
            next = key(controls,"▶", R.string.review_next,1,()->step(1));
            mode = key(tools,"2D", R.string.review_mode,1,this::switchMode);
            key(tools,"−", R.string.review_out,1,()->zoom(.85f)).setTextSize(20);
            key(tools,"+", R.string.review_in,1,()->zoom(1.18f)).setTextSize(20);
            key(tools,"↺", R.string.review_reset,1,()->{cube.resetViewRotation();zoom(0);}).setTextSize(21);
            dialog.setContentView(new ReviewLayout());
            dialog.setOnDismissListener(d -> {
                clock.pause();
                stage.removeCallbacks(this);
                text.removeCallbacks(follow);
                if (review == this) review = null;
            });
            dialog.show();
            dialog.getWindow().setLayout(-1,-1);
            render();
        }

        int dp(int value){return Math.round(value*a.getResources().getDisplayMetrics().density);}

        GradientDrawable fill(int color) {
            GradientDrawable d = new GradientDrawable();
            d.setColor(color);
            d.setCornerRadius(dp(15));
            return d;
        }

        Button key(LinearLayout row, String label, int description, int weight, Runnable click) {
            boolean primary = description == R.string.review_play;
            Button b = new Button(a);
            b.setText(label);
            b.setContentDescription(a.getString(description));
            b.setTextSize(primary ? 16 : 15);
            b.setSingleLine();
            b.setTextColor(primary ? Color.WHITE : 0xff12515b);
            b.setMinWidth(0);
            b.setMinHeight(0);
            b.setPadding(0,0,0,0);
            b.setGravity(Gravity.CENTER);
            if (Build.VERSION.SDK_INT >= 21) b.setStateListAnimator(null);
            StateListDrawable bg = new StateListDrawable();
            bg.addState(new int[]{android.R.attr.state_pressed},fill(primary?0xff00564e:0xffb8dcd9));
            bg.addState(new int[0],fill(primary?0xff00796d:0xffdaecec));
            b.setBackgroundDrawable(bg);
            b.setOnClickListener(v->click.run());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,-1,weight);
            lp.setMargins(dp(3),dp(2),dp(3),dp(2));
            row.addView(b,lp);
            return b;
        }

        void zoom(float factor){
            float s=factor==0?1:clamp(cube.getScaleX()*factor,.55f,2.5f);
            cube.setScaleX(s);cube.setScaleY(s);net.setScaleX(s);net.setScaleY(s);
        }

        void switchMode(){
            flat = !flat;
            mode.setText(flat?"3D":"2D");
            net.setVisibility(flat?View.VISIBLE:View.GONE);
            cube.setVisibility(flat?View.GONE:View.VISIBLE);
            render();
        }

        void changeSpeed(){
            rate = (rate+1)%speeds.length;
            speed.setText(labels[rate]);
            speed.setContentDescription(a.getString(R.string.review_speed)+" "+labels[rate]);
        }

        void reveal(){
            Layout layout = text.getLayout();
            if (layout == null || shown < 0) return;
            int line = layout.getLineForOffset(offsets[shown]);
            int y = text.getTotalPaddingTop() + layout.getLineTop(line);
            if (shown==0) scroll.scrollTo(0,0);
            else if (y < scroll.getScrollY() || y + layout.getLineBottom(line)-layout.getLineTop(line) > scroll.getScrollY()+scroll.getHeight())
                scroll.scrollTo(0,Math.max(0,y-scroll.getHeight()/3));
        }

        void jump(int pos){interacted=true;clock.seek(pos);render();}
        void step(int direction){interacted=true;clock.step(direction);startClock();}
        void pause(){clock.pause();render();}
        void toggle(){interacted=true;if(clock.playing())pause();else{clock.play();startClock();}}
        void startClock(){lastFrame=SystemClock.uptimeMillis();run();}

        @Override public void run(){
            if(!dialog.isShowing())return;
            long now=SystemClock.uptimeMillis();
            boolean reduced=Build.VERSION.SDK_INT>=26 && !android.animation.ValueAnimator.areAnimatorsEnabled();
            clock.advance((now-lastFrame)*speeds[rate],reduced);
            lastFrame=now;
            render();
        }

        void render(){
            stage.removeCallbacks(this);
            int pos=clock.position();
            if(shown!=pos){
                shown=pos;
                count.setText(pos+" / "+seek.getMax());
                seek.setProgress(pos);
                // Notify DynamicLayout of span changes so cached text blocks redraw too.
                Spannable spans=(Spannable)text.getText();
                spans.removeSpan(marker);
                if(pos>0)spans.setSpan(marker,offsets[pos],pos==seek.getMax()?spans.length():offsets[pos+1]-2,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                text.invalidate();
                text.removeCallbacks(follow);
                text.post(follow);
                previous.setEnabled(pos>0);
                next.setEnabled(pos<seek.getMax());
                previous.setAlpha(previous.isEnabled()?1f:.38f);
                next.setAlpha(next.isEnabled()?1f:.38f);
                net.state=clock.state();
                net.invalidate();
            }
            int label=clock.playing()?R.string.review_pause:interacted&&clock.ended()?R.string.review_replay:R.string.review_play;
            if(label!=playLabel){
                playLabel=label;
                play.setText((clock.playing()?"Ⅱ  ":"▶  ")+a.getString(label));
                play.setContentDescription(a.getString(label));
            }
            if(!flat)cube.showReplayFrame(clock.source(),clock.move(),clock.fraction());
            if(clock.running()){
                if(Build.VERSION.SDK_INT>=16)stage.postOnAnimation(this);
                else stage.postDelayed(this,16);
            }
        }

        // Switch to side-by-side controls on a short landscape display without recreating the clock.
        final class ReviewLayout extends ViewGroup {
            final View[] parts={header,scroll,stage,seek,controls,tools};
            final Rect[] boxes=new Rect[parts.length];
            ReviewLayout(){
                super(a);
                setBackgroundColor(0xffedf6f6);
                for(int i=0;i<parts.length;i++){boxes[i]=new Rect();addView(parts[i]);}
            }
            @Override protected void onMeasure(int ws,int hs){
                int w=MeasureSpec.getSize(ws), h=MeasureSpec.getSize(hs);
                setMeasuredDimension(w,h);
                int pad=dp(8), bottom=h-pad;
                boolean wide=w>h && w>=dp(430);
                int left=wide?Math.min(w/2,w-dp(244)):pad, right=w-pad;
                int row=Math.min(dp(50),Math.max(1,(h-pad*2)/6));
                int bar=bottom-row*3;
                int formulaEnd=wide?bar:Math.min(pad+row+dp(110),pad+row+Math.max(0,bar-pad-row)/3);
                boxes[0].set(left,pad,right,pad+row);
                boxes[1].set(left,pad+row,right,formulaEnd);
                if(wide)boxes[2].set(0,0,left,h);else boxes[2].set(0,formulaEnd,w,bar);
                for(int i=3;i<6;i++)boxes[i].set(left,bar+(i-3)*row,right,bar+(i-2)*row);
                for(int i=0;i<parts.length;i++)parts[i].measure(exact(boxes[i].width()),exact(boxes[i].height()));
            }
            int exact(int n){return MeasureSpec.makeMeasureSpec(Math.max(0,n),MeasureSpec.EXACTLY);}
            @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
                for(int i=0;i<parts.length;i++){
                    Rect box=boxes[i];parts[i].layout(box.left,box.top,box.right,box.bottom);
                }
            }
        }
    }
    final class Net extends View {
        String state;final Paint paint=new Paint(1);final int[] cols={1,2,1,1,0,3},rows={0,1,1,2,1,1};
        Net(){super(a);}
        @Override protected void onDraw(Canvas c){if(state==null)return;float u=Math.min(getWidth()/13f,getHeight()/10f);float[] rad=new float[8];Path path=new Path();RectF box=new RectF();
            for(int i=0;i<54;i++){int f=i/9,r=i%9/3,j=i%3;float x=(getWidth()-12.6f*u)/2+(cols[f]*3.2f+j)*u,y=(getHeight()-9.4f*u)/2+(rows[f]*3.2f+r)*u;
                box.set(x,y,x+u,y+u);paint.setColor(0xff263342);c.drawRect(box,paint);box.inset(.026f*u,.026f*u);
                for(int k=0;k<4;k++)rad[2*k]=rad[2*k+1]=CapShape.radius(3,r,j,k)*u*.948f;
                path.rewind();path.addRoundRect(box,rad,Path.Direction.CW);paint.setColor(SmartCubeImageView.faceColor(state.charAt(i)));c.drawPath(path,paint);}
        }
    }
}
