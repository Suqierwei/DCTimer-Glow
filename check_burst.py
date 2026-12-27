"""Exercise the production layer with a fake view layout, animator and canvas."""
from pathlib import Path
import subprocess,tempfile,xml.etree.ElementTree as ET
root=Path(__file__).resolve().parent/'app/src/main'
ns='{http://schemas.android.com/apk/res/android}'
layout=ET.parse(root/'res/layout/fragment_timer.xml').getroot()
items={v.get(ns+'id'):v for v in layout}
layer=items['@+id/pb_burst']
assert layer.get(ns+'visibility')=='invisible' and layer.get(ns+'clickable')=='false'
assert list(layout).index(layer)<list(layout).index(items['@+id/tv_timer'])
src=(root/'java/com/dctimer/view/PbBurstView.java').read_text()
src=src[src.index('public final class'):].replace('public final class','final class')
code='''import java.util.Random;
class Build {static class VERSION {static int SDK_INT=35;}}
class Context{} class AttributeSet{} class LinearInterpolator{}
class View {
 static final int VISIBLE=0,INVISIBLE=4; int width,height,vis=INVISIBLE;
 View(Context c,AttributeSet a){} View(){}
 int getWidth(){return width;}int getHeight(){return height;}
 int getLeft(){return 0;}int getTop(){return 0;}
 View getResources(){return this;}View getDisplayMetrics(){return this;}float density=3;
 void invalidate(){}int getVisibility(){return vis;}void setVisibility(int v){vis=v;}
 int getParent(){return 42;}boolean isShown(){return true;}View getMatrix(){return this;}
 void mapRect(RectF r){}protected void onDraw(Canvas c){}protected void onDetachedFromWindow(){}
}
class TextView extends View{}class GlowDigits extends TextView{void digitBounds(RectF r){r.set(width*.3f,height*.24f,width*.7f,height*.36f);}}
class RectF {float l,r,t,b;RectF(){}RectF(float a,float y,float c,float d){set(a,y,c,d);}
 void set(float a,float y,float c,float d){l=a;t=y;r=c;b=d;} float centerX(){return (l+r)/2;}float centerY(){return (t+b)/2;}
 float width(){return r-l;}float height(){return b-t;}void offset(int x,int y){set(l+x,t+y,r+x,b+y);}
 boolean isEmpty(){return width()<=0||height()<=0;}static boolean intersects(RectF a,RectF b){return a.r>b.l&&a.l<b.r&&a.t<b.b&&a.b>b.t;}}
class Paint {static int ANTI_ALIAS_FLAG;static class Align{static int CENTER;}static class Style{static int FILL,STROKE;}
 Paint(int f){}void setTextAlign(int v){}void setTextSize(float f){}float ascent(){return -30;}float descent(){return 10;}
 void setColor(int v){}void setAlpha(int v){assert v>=0&&v<=255;}void setStyle(int v){}void setStrokeWidth(float v){} }
class Canvas {int depth,emoji,paper,party;float x,y;
 void drawText(String s,float a,float b,Paint p){emoji++;if(s.equals("🎉")||s.equals("🎊"))party++;}
 void drawCircle(float a,float b,float r,Paint p){assert r>0;}
 void drawRoundRect(RectF r,float a,float b,Paint p){assert !r.isEmpty();paper++;}
 int save(){return ++depth;}void translate(float a,float b){assert Float.isFinite(a)&&Float.isFinite(b);x=a;y=b;}
 void rotate(float v){}void restoreToCount(int i){assert depth==i;depth--;}}
class Animator{}class AnimatorListenerAdapter{public void onAnimationEnd(Animator a){}}
class ValueAnimator extends Animator {
 static boolean enabled=true;static int runs;static ValueAnimator latest;
 float f;AnimatorListenerAdapter end;java.util.function.Consumer<ValueAnimator> update;
 static boolean areAnimatorsEnabled(){return enabled;}static ValueAnimator ofFloat(float a,float b){return new ValueAnimator();}
 void setInterpolator(LinearInterpolator i){}void setDuration(long ms){assert ms==2600;}float getAnimatedFraction(){return f;}
 void addUpdateListener(java.util.function.Consumer<ValueAnimator> l){update=l;}void addListener(AnimatorListenerAdapter l){end=l;}
 void start(){latest=this;runs++;}void frame(int ms){f=ms/2600f;update.accept(this);}void cancel(){end.onAnimationEnd(this);}}
class BurstTest {
 public static void main(String[] args){
  PbBurstView v=new PbBurstView(null,null);GlowDigits d=new GlowDigits();Canvas c=new Canvas();
  v.burst(d);assert v.vis==0;v.onDraw(c);assert ValueAnimator.runs==0;
  d.width=v.width=1080;d.height=v.height=2160;v.onDraw(c);assert ValueAnimator.runs==1;
  ValueAnimator one=ValueAnimator.latest;one.frame(180);v.onDraw(c);assert c.party>0 && c.paper>0;
  c.emoji=c.party=0;one.frame(400);v.onDraw(c);assert c.party>0 && c.emoji>=10;
  v.burst(d);v.onDraw(c);one.cancel();assert v.vis==0 && ValueAnimator.runs==2;
  v.clear();assert v.vis==4;v.burst(d);v.clear();v.onDraw(c);assert ValueAnimator.runs==2;
  ValueAnimator.enabled=false;v.burst(d);assert v.vis==4;ValueAnimator.enabled=true;
  for(int w:new int[]{720,1080,2400}){d.width=v.width=w;d.height=v.height=w==2400?1080:1800;
   v.burst(d);v.onDraw(c);ValueAnimator a=ValueAnimator.latest;
   for(int t=0;t<2600;t+=8){a.frame(t);v.onDraw(c);assert c.depth==0;}
   a.end.onAnimationEnd(a);assert v.vis==4;}
  v.burst(d);v.onDetachedFromWindow();assert v.vis==4;
  System.out.println("PASS: zero-size first PB, both waves, cancel/restart, disabled animations, portrait/landscape, end/detach");
 }
}
'''+src
with tempfile.TemporaryDirectory() as tmp:
    f=Path(tmp)/'BurstTest.java';f.write_text(code)
    subprocess.run(['javac',str(f)],check=True)
    subprocess.run(['java','-ea','-cp',tmp,'BurstTest'],check=True)
