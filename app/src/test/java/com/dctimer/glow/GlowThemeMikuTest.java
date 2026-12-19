package com.dctimer.glow;

import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class GlowThemeMikuTest {
    @Test
    public void mikuThemeIsAnimeTheme() {
        GlowTheme.preset = GlowTheme.PRESET_MIKU;
        assertTrue(GlowTheme.isAnimePreset());
        assertTrue(GlowTheme.isMikuPreset());
    }
}
