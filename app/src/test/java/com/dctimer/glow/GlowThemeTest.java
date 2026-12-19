package com.dctimer.glow;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class GlowThemeTest {
    @Test
    public void alphaPreservesRgbAndClampsPercent() {
        int color = 0xFF123456;
        assertEquals(0xFF123456, GlowTheme.withAlpha(color, 100));
        assertEquals(0x00123456, GlowTheme.withAlpha(color, 0));
        assertEquals(0x80123456, GlowTheme.withAlpha(color, 50));
        assertEquals(0xFF123456, GlowTheme.withAlpha(color, 300));
        assertEquals(0x00123456, GlowTheme.withAlpha(color, -20));
    }

    @Test
    public void clampKeepsSettingsInSupportedRange() {
        assertEquals(0, GlowTheme.clamp(-5, 0, 100));
        assertEquals(100, GlowTheme.clamp(180, 0, 100));
        assertEquals(42, GlowTheme.clamp(42, 0, 100));
    }

    @Test
    public void hexColorIsRgbWithoutAlpha() {
        assertEquals("#123456", GlowTheme.hexColor(0xFF123456));
        assertEquals("", GlowTheme.hexColor(0));
    }

    @Test
    public void resetRestoresSakuraDefault() {
        GlowTheme.preset = GlowTheme.PRESET_CLASSIC;
        GlowTheme.bgKind = GlowTheme.BG_VIDEO;
        GlowTheme.timerAlpha = 10;
        GlowTheme.timerColor = 0xFF00FF00;
        GlowTheme.formulaFont = 6;
        GlowTheme.reset();
        assertEquals(GlowTheme.PRESET_MIKU, GlowTheme.preset);
        assertEquals(GlowTheme.BG_PRESET, GlowTheme.bgKind);
        assertEquals(100, GlowTheme.timerAlpha);
        assertEquals(0, GlowTheme.timerColor);
        assertEquals(-1, GlowTheme.formulaFont);
        assertEquals(100, GlowTheme.formulaAlpha);
        assertEquals("", GlowTheme.videoUri);
    }
}
