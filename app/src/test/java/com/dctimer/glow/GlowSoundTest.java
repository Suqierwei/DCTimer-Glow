package com.dctimer.glow;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GlowSoundTest {
    @Test
    public void resetRestoresAllSoundSwitchesAndVolume() {
        GlowSound.inspectionCountdown = false;
        GlowSound.timerStart = false;
        GlowSound.timerStop = false;
        GlowSound.volume = 0;
        GlowSound.reset();
        assertTrue(GlowSound.inspectionCountdown);
        assertTrue(GlowSound.timerStart);
        assertTrue(GlowSound.timerStop);
        assertEquals(80, GlowSound.volume);
    }

    @Test
    public void switchesAreIndependent() {
        GlowSound.reset();
        GlowSound.timerStart = false;
        assertFalse(GlowSound.timerStart);
        assertTrue(GlowSound.timerStop);
        assertTrue(GlowSound.inspectionCountdown);
    }
}
