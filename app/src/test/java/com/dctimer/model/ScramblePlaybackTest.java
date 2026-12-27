package com.dctimer.model;

import com.dctimer.util.CubeOrientation;
import cs.min2phase.Tools;
import org.junit.Test;
import static org.junit.Assert.*;

public class ScramblePlaybackTest {
    private static final String SAMPLE = "B2 D R2 D B2 F2 D B2 U B2 R' B2 U' R2 B D2 U L' R2 B L'";
    private static ScramblePlayback player(String s, int at) {
        return new ScramblePlayback(s.split(" "), CubeOrientation.DEFAULT, at);
    }

    @Test public void screenshotAtAllOrientationsAndPrefixes() {
        int tested = 0;
        for(int d=0;d<6;d++) for(int f=0;f<6;f++) {
            if(d==f || (d^1)==f) continue;
            CubeOrientation o = CubeOrientation.of(d,f);
            String[] seq = o.transformScramble(SAMPLE).split(" ");
            ScramblePlayback p = new ScramblePlayback(seq,o,-1);
            assertEquals(21,p.position());
            String prefix="";
            for(int i=0;i<=seq.length;i++) {
                p.seek(i);
                assertEquals(o.transformFaceletColors(Tools.fromScramble(prefix)),p.state());
                if(i<seq.length) prefix+=seq[i]+" ";
                tested++;
            }
        }
        assertEquals(528,tested);
    }

    @Test public void firstPlayFromEndAndPauseInTurn() {
        ScramblePlayback p=player(SAMPLE,-1);
        p.play();
        assertEquals(1,p.position());
        assertEquals(Tools.fromScramble(""),p.source());
        p.advance(210,false);
        assertEquals(.5f,p.fraction(),.001f);
        p.pause();
        p.advance(50000,false);
        assertEquals(.5f,p.fraction(),.001f);
        p.play();p.advance(210,false);
        assertEquals(-1,p.move());
        assertEquals(Tools.fromScramble("B2"),p.source());
        p.pause();p.play();p.advance(230,false);
        assertEquals(2,p.position());
        p.advance(140,false);
        assertEquals(.5f,p.fraction(),.001f);
        assertEquals(Tools.fromScramble("B2 D"),p.state());
    }

    @Test public void forwardReverseAndScrubbingInterrupt() {
        ScramblePlayback p=player("R U2 D'",1);
        p.step(1);p.advance(420,false);
        assertFalse(p.running());
        assertEquals(Tools.fromScramble("R U2"),p.source());
        p.step(-1);p.advance(210,false);
        assertEquals(-.5f,p.fraction(),.001f);
        assertEquals(Tools.fromScramble("R"),p.state());
        p.seek(3);p.advance(8000,false);
        assertTrue(p.ended());
        p.play();p.advance(35,false);p.seek(0);
        assertFalse(p.running());assertEquals(0,p.position());assertEquals(-1,p.move());
        p.step(-1);assertFalse(p.running());
    }

    @Test public void slowFastReducedAndStalledPlaybackFinishOnce() {
        for(boolean reduced:new boolean[]{true,false}) for(float frame:new float[]{4,8,16,33,5000}) {
            ScramblePlayback p=player(SAMPLE,0);
            p.play();int step=0;
            for(int i=0;p.running()&&i<5000;i++) {
                p.advance(frame,reduced);
                if(p.position()!=step) assertEquals(++step,p.position());
                if(reduced)assertEquals(-1,p.move());
            }
            assertEquals(21,step);assertTrue(p.ended());assertFalse(p.running());
            assertEquals(Tools.fromScramble(SAMPLE),p.source());
        }
    }

    @Test public void handlesEveryMoveAndFastButtonPresses() {
        ScramblePlayback p=player("U U2 U' R R2 R' F F2 F' D D2 D' L L2 L' B B2 B'",0);
        for(int i=0;i<18;i++) {p.step(1);assertEquals(i,p.move());p.advance(10,false);}
        for(int i=17;i>=0;i--) {p.step(-1);assertEquals(i,p.move());p.advance(10,false);}
        p.advance(500,false);assertEquals(Tools.fromScramble(""),p.source());
    }
}
