"""Run the actual tab cache branches with a strict JVM fake; not a GPU visual test."""
from pathlib import Path
from tempfile import TemporaryDirectory
import subprocess

root = Path(__file__).resolve().parent / 'app/src/main/java/com/dctimer/activity'
panel = (root / 'LiquidPanel.java').read_text()
tabs = (root / 'GlassTabs.java').read_text()
assert 'v.draw(capture)' not in tabs and 'eraseColor' not in tabs
plate = panel[panel.index('private Bitmap tabPlate;'):panel.index('private void drawSurface(')]
source = tabs[tabs.index('private boolean prepareSource('):tabs.index('@Override protected void dispatchDraw')]
code = '''
public class PlateTest {
  static class Bitmap {
    int w,h; boolean published; static int allocations; static boolean oom;
    static class Config {static int ARGB_8888;}
    static Bitmap createBitmap(int w,int h,int config){
      if(oom)throw new OutOfMemoryError();
      Bitmap b=new Bitmap(); b.w=w;b.h=h;allocations++;return b;
    }
    int getWidth(){return w;} int getHeight(){return h;}
  }
  static class Canvas {
    Bitmap b; Canvas(Bitmap b){this.b=b;assert b==null || !b.published;}
    void write(){assert b==null || !b.published;}
    void drawColor(int c){write();}
    void drawBitmap(Bitmap src,Object x,Object y,Paint p){write();src.published=true;}
    void drawRoundRect(RectF r,float x,float y,Paint p){write();}
    void translate(float x,float y){} void scale(float x,float y){}
    int save(){return 1;} void restoreToCount(int i){} boolean isHardwareAccelerated(){return true;}
  }
  static class Paint {
    static int FILTER_BITMAP_FLAG; static class Style {static int STROKE,FILL;}
    Paint(int i){} void setStyle(int s){} void setAlpha(int x){} void setColor(int x){}
    void setShader(Object x){} void setStrokeWidth(float x){}
  }
  static class Rect {
    int left,top,w=504,h=168; boolean isEmpty(){return w*h==0;}
    int width(){return w;} int height(){return h;}
    float exactCenterX(){return w/2f;}float exactCenterY(){return h/2f;}
  }
  static class RectF extends Rect {void set(Rect r){} void inset(float a,float b){}}
  static class Host {int y;void getLocationInWindow(int[] a){a[1]=y;}float getScaleX(){return 1;}}
  static class Log {static void w(Object... a){}}
  static class LiquidPanel {
    int kind=1,TABS=1,alpha=255,calls; boolean clear=true,dark;
    int[] a=new int[2],b=new int[2]; Host host=new Host(),frame=new Host();
    Rect bounds=new Rect();RectF rect=new RectF();float dp=3,radius=66; Paint p=new Paint(0);
    Rect getBounds(){return bounds;}
    void drawSurface(Canvas c){c.write();calls++;}void finish(Canvas c,RectF r,float x){}
    PLATE
  }
  static class Drawable { Rect getBounds(){return new Rect();} void draw(Canvas c){c.write();} }
  static class TextView {
    int length(){return caption;}Drawable[] getCompoundDrawables(){return new Drawable[]{null,new Drawable()};}
    int getLeft(){return 1;}int getTop(){return 0;}int getPaddingTop(){return 0;}int getWidth(){return 168;}
    void draw(Canvas c){c.write();}
  }
  static class KyantTabs {
    KyantTabs(Object ctx,Bitmap b){setSource(b);}void setSource(Bitmap b){b.published=true;}
  }
  static int caption; int id=1,sourceChecked; Bitmap icons,sourcePlate; KyantTabs lens;
  int getCheckedRadioButtonId(){return id;}int getWidth(){return 504;}int getHeight(){return 168;}
  int getChildCount(){return 3;} TextView getChildAt(int i){return new TextView();}Object getContext(){return this;}
  SOURCE
  public static void main(String[] args){
    Canvas screen=new Canvas(null);LiquidPanel p=new LiquidPanel();PlateTest t=new PlateTest();
    assert !t.prepareSource(p,screen);
    for(int i=0;i<921;i++){p.draw(screen);assert t.prepareSource(p,screen);}
    assert p.calls==1 && Bitmap.allocations==2;
    Bitmap first=p.tabPlate();
    for(int i=0;i<30;i++){t.id=1+(i+1)%3;p.draw(screen);assert t.prepareSource(p,screen);assert p.tabPlate()==first;}
    assert p.calls==1 && Bitmap.allocations==32;
    t.caption=1;p.host.y=1250;p.draw(screen);assert t.prepareSource(p,screen);
    assert first!=p.tabPlate() && p.calls==2;
    Bitmap last=p.tabPlate();p.host.y=0;Bitmap.oom=true;p.draw(screen);assert p.tabPlate()==last;
    LiquidPanel cold=new LiquidPanel();cold.draw(screen);assert cold.tabPlate()==null;
    System.out.println("PASS: 921 repeated draws, 30 tab changes, relocation, cold/warm allocation failures");
  }
}
'''.replace('PLATE',plate).replace('SOURCE',source)
for value in ('@Override','android.widget.','android.graphics.drawable.','android.util.'):
    code=code.replace(value,'')
with TemporaryDirectory() as tmp:
    p=Path(tmp)/'PlateTest.java'
    p.write_text(code.replace('android.os.Build.VERSION.SDK_INT','35'))
    subprocess.run(['java','-ea',str(p)],check=True)
