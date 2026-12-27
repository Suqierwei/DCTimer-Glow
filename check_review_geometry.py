"""Check actual Android renderer coordinates on the JVM against min2phase permutations."""
from pathlib import Path
import subprocess, tempfile

base=Path(__file__).resolve().parent
src=(base/'app/src/main/java/com/dctimer/view/SmartCubeImageView.java').read_text()
classes=base/'app/build/intermediates/javac/release/compileReleaseJavaWithJavac/classes'

def section(start,stop):
    i=src.index(start)
    return src[i:src.index(stop,i)]

code='''import java.util.*;
import cs.min2phase.Tools;
class GeometryTest {
'''+section('    private static final float FACE_DISTANCE', '    private static final float MIN_VISIBLE')+'''
    float viewYawDegrees,viewPitchDegrees;
    static Facelet[] tiles=buildFacelets();
'''+section('    private Vec3 rotateAroundAxis','    private int shadeSticker')+section('    private static Facelet[] buildFacelets()', '    private static class RenderTile')+src[src.index('    private static class Vec3'):src.rindex('}')]+'''
    boolean same(Vec3 a,Vec3 b){return Math.abs(a.x-b.x)<.0001 && Math.abs(a.y-b.y)<.0001 && Math.abs(a.z-b.z)<.0001;}
    String rotate(String state,int move,float sign){
        MoveSpec spec=MoveSpec.fromMove(move);
        char[] result=new char[54];int turned=0;
        for(int i=0;i<54;i++){
            Vec3 p=tiles[i].center;
            if(spec.belongsToLayer(p)) {p=rotateAroundAxis(p,spec.axis,spec.angleDegrees*sign);turned++;}
            int dest=-1;
            for(int j=0;j<54;j++)if(same(tiles[j].center,p))dest=j;
            assert dest>=0 && result[dest]==0;
            result[dest]=state.charAt(i);
        }
        assert turned==21;
        return new String(result);
    }
    void test(){
        Random random=new Random(330);
        for(int k=0;k<64;k++){
            int[] prefix=new int[k];for(int i=0;i<k;i++)prefix[i]=random.nextInt(18);
            String state=Tools.fromScramble(prefix);
            for(int m=0;m<18;m++){
                int[] next=Arrays.copyOf(prefix,k+1);next[k]=m;
                String target=Tools.fromScramble(next);
                assert rotate(state,m,1).equals(target):m;
                assert rotate(target,m,-1).equals(state):m;
            }
        }
        System.out.println("PASS 2304 moves: 18 forward/inverse layer transforms x 64 starting positions");
    }
    public static void main(String[] args){new GeometryTest().test();}
}
'''
with tempfile.TemporaryDirectory() as temp:
    f=Path(temp)/'GeometryTest.java'
    f.write_text(code)
    subprocess.run(['javac','-cp',str(classes),str(f)],check=True)
    subprocess.run(['java','-ea','-cp',temp+':'+str(classes),'GeometryTest'],check=True)
