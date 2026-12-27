"""Run the actual drawing path against a JVM geometry-checking canvas."""
from pathlib import Path
import subprocess,tempfile
root=Path(__file__).resolve().parent/'app/src/main/java/com/dctimer'
s=(root/'widget/LiquidSeekBar.java').read_text();a=(root/'activity/RailLens.java').read_text()
assert 'onTouchEvent' not in s
seek=a[a.index('public void seek('):a.index('private ListGlass.Paper')]
assert 'Bitmap' not in seek and 'lens.draw(' not in seek and 'new ' not in seek
coords=s[s.index('float fraction='):s.index('lens.seek(')]
gutter=s[s.index('int gutter='):s.index('setPadding(gutter')]
script='''class SliderTest {
 float dp; int progress,max=200,min=5;int getProgress(){return progress;}int getMax(){return max;}
 static class Motion {float pressure;}Motion motion=new Motion();void stepMotion(){}
 static class Color {static int WHITE;}
 static class ListGlass {static boolean night(SliderTest s){return false;}}
 static class Paint {static class Style{static int FILL;}void setStyle(int v){}void setColor(int c){}void setShader(Object o){}void setAlpha(int a){}}
 Paint p=new Paint();static class Transform{void setScale(float a,float b){}void postTranslate(float a,float b){}void setLocalMatrix(Transform m){}}
 Transform matrix=new Transform(),active=new Transform(),bead=new Transform();
 SliderTest host=this;boolean isEnabled(){return true;}
 static class Rail {float left,right;void set(float l,float t,float r,float b){left=l;right=r;}boolean isEmpty(){return right<=left;}}
 Rail rail=new Rail();class Canvas{float total;int circles;
    void drawCircle(float x,float y,float r,Paint p){assert x-r>=0 && x+r<=total && r>0 && r<=y:dp+" x="+x+" r="+r;circles++;}
    void drawRoundRect(Rail r,float a,float b,Paint p){assert !r.isEmpty();}}
 SEEK
 void test(boolean rtl){GUTTER float left=gutter,right=Math.round(160*dp)-left;
 Canvas c=new Canvas();c.total=Math.round(160*dp);float last=rtl?right:left;
 for(progress=min;progress<=max;progress++){
 COORDS
 assert rtl?x<=last:x>=last;last=x;
 for(int press=0;press<=1;press++){
 motion.pressure=press;seek(c,x,20*dp,left,right,rtl);assert rtl?rail.left==x:rail.right==x;
 }}assert c.circles==(max-min+1)*6;assert last==(rtl?left:right);}
 public static void main(String[]args){SliderTest s=new SliderTest();for(int i=120;i<=640;i++){s.dp=i/160f;s.test(true);s.test(false);}System.out.println("PASS: slider geometry, 408464 frames incl. RTL, both endpoints, pressed/released");}
}'''.replace('SEEK',seek).replace('COORDS',coords).replace('GUTTER',gutter)
with tempfile.TemporaryDirectory() as temp:
    f=Path(temp)/'SliderTest.java';f.write_text(script);subprocess.run(['java','-ea',str(f)],check=True)
