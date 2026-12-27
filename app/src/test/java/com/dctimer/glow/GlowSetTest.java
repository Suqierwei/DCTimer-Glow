package com.dctimer.glow;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class GlowSetTest {
    @Test public void landscapeReservesPortraitWidthAndHalfScreenForText() {
        assertEquals(0,GlowSet.inset(360,800));
        for(int width:new int[]{401,600,900,1300}) {
            int inset=GlowSet.inset(width,400);
            assertTrue(inset>=400*506/1170);
            assertTrue(inset<width*.5);
        }
    }
    @Test public void allPacksAreDistinctAndRecoverFromUnknownIndices() {
        Set<String> files=new HashSet<>();
        for(int i=0;i<GlowTheme.PRESET_COUNT;i++) {
            GlowSet set=GlowSet.of(i);
            assertTrue(files.add(set.bank()));
            assertTrue(set.timerFace<GlowTheme.FONT_COUNT && set.moveFace<GlowTheme.FONT_COUNT);
            assertTrue(set.timerSp>=30 && set.timerSp<=160 && set.moveSp>=12 && set.moveSp<=72);
        }
        assertEquals(GlowTheme.PRESET_MIKU,GlowSet.of(-1).id);
        assertEquals(GlowTheme.PRESET_MIKU,GlowSet.of(1000).id);
    }
    @Test public void crossoverCollectionHasFortyCompleteDistinctSkins() {
        assertEquals(47,GlowTheme.PRESET_COUNT);
        int[] count=new int[10];
        count[0]=7; // original Glow sets 0–6
        java.util.Set<Integer> skins=new HashSet<>();
        for(int id=GlowTheme.PRESET_CROSSOVER_START;id<GlowTheme.PRESET_COUNT;id++) {
            GlowSet set=GlowSet.of(id);
            assertTrue(set.skin>=1&&set.skin<=11);
            skins.add(set.skin);
            assertTrue(set.timerTracking>=-.05f&&set.timerTracking<=.15f);
            assertTrue(set.moveTracking>=-.05f&&set.moveTracking<=.15f);
            assertTrue(set.highlight!=0);
            count[set.family()]++;
        }
        assertArrayEquals(new int[]{7,4,6,6,5,4,4,3,4,4},count);
        assertEquals(11,skins.size());
    }
}
