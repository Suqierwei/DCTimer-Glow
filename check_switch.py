"""Geometry, contrast and recycled binding checks; not an Android screenshot test."""
from pathlib import Path
import re, subprocess, tempfile, xml.etree.ElementTree as ET

main=Path(__file__).resolve().parent/'app/src/main'
pkg=main/'java/com/dctimer'
rail=(pkg/'activity/RailLens.java').read_text()
rows=(pkg/'activity/ListGlass.java').read_text()
adapter=(pkg/'adapter/SettingAdapter.java').read_text()
layout=ET.parse(main/'res/layout/setting_list_item.xml').find('.//Switch')
assert layout.attrib['{http://schemas.android.com/apk/res/android}minHeight']=='48dp'
assert 'getTrackDrawable().draw(' not in rail
assert 'setSwitchMinWidth(width)' in rows and 'rail.setSize(width,' in rows

def rgb(v):return [(v>>i)&255 for i in (16,8,0)]
def luminance(color):
    c=[v/255 for v in color]
    return sum(w*(v/12.92 if v<=.04045 else ((v+.055)/1.055)**2.4) for v,w in zip(c,[.2126,.7152,.0722]))
def contrast(a,b):
    x,y=sorted([luminance(a),luminance(b)])
    return (y+.05)/(x+.05)

night,day=[int(v,16) for v in re.findall(r'0x[0-9a-f]{8}',next(line for line in rows.splitlines() if 'int readingVeil' in line))]
for folder,veil,wall in [('values',day,0),('values-night',night,255)]:
    bg=[round((v*(veil>>24)+wall*(255-(veil>>24)))/255) for v in rgb(veil)]
    colors={k.attrib['name']:rgb(int(k.text[1:],16)) for k in ET.parse(main/'res'/folder/'setting_colors.xml').getroot()}
    title=ET.parse(main/'res'/folder/'colors.xml').find(".//color[@name='colorText']").text[1:]
    colors['title']=rgb(int(''.join(v*2 for v in title) if len(title)==3 else title,16))
    for name,ink in colors.items():
        ratio=contrast(bg,ink)
        print(folder,name,round(ratio,2))
        assert ratio>=(3 if name=='settingHint' else 4.5)

width=re.search(r'static final int TRACK_DP=.*?;',rail).group()
slot=re.search(r'public int getIntrinsicWidth\(\).*?\}',rail).group()
bind=adapter[adapter.index('int settingId=getSettingId(map);',adapter.index('vh.writingSwitch=true;')):adapter.index('}finally{vh.writingSwitch=false;')]
src='''
class SwitchCheck {
  WIDTH
  float dp; Object toggle=this;
  SLOT
  boolean on; int changes,jumps,boundSwitchId=-1; SwitchCheck sw=this,vh=this;
  boolean isChecked(){return on;}
  void setChecked(boolean value){on=value;changes++;}
  void jumpDrawablesToCurrentState(){jumps++;}
  int getSettingId(java.util.Map<String,Object> m){return (int)m.get("id");}
  void bind(int id,boolean value){
    java.util.Map<String,Object> map=java.util.Map.of("id",id,"detail",value);
    BIND
  }
  public static void main(String[] args){
    SwitchCheck s=new SwitchCheck();
    for(int dpi=120;dpi<=640;dpi++){
      s.dp=dpi/160f;
      int slot=s.getIntrinsicWidth(), track=Math.max(Math.round(TRACK_DP*s.dp),slot*2);
      assert track==Math.round(48*s.dp) && slot>=22*s.dp && track-slot>=22*s.dp;
    }
    for(int i=0;i<1000;i++){
      s.bind(1+i%2,i%2==0);assert s.jumps==i+1;
      s.bind(1+i%2,i%2==0);assert s.jumps==i+1;
    }
    assert s.changes==1000;
    s.bind(2,true);assert s.changes==1001 && s.jumps==1000;
    System.out.println("PASS: 521 densities, 1000 recycled rows, same-item toggles and rebinds");
  }
}
'''.replace('WIDTH',width).replace('SLOT',slot).replace('BIND',bind)
with tempfile.TemporaryDirectory() as d:
    f=Path(d)/'SwitchCheck.java'; f.write_text(src)
    subprocess.run(['java','-ea',str(f)],check=True)
