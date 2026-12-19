package com.dctimer.glow;

import android.content.SharedPreferences;

/** User preferences for the short Glow timing feedback sounds. */
public final class GlowSound {
    public static final String KEY_INSPECTION = "glow_snd_inspect";
    public static final String KEY_START = "glow_snd_start";
    public static final String KEY_STOP = "glow_snd_stop";
    public static final String KEY_VOLUME = "glow_snd_volume";

    /** Soft per-second ticks + urgent final 3 seconds + timeout buzzer. */
    public static boolean inspectionCountdown = true;
    /** Sparkling chime at the moment the timer begins running. */
    public static boolean timerStart = true;
    /** Soft bell when the timer stops. */
    public static boolean timerStop = true;
    /** 0..100. */
    public static int volume = 80;

    private GlowSound() {
    }

    public static void load(SharedPreferences sp) {
        inspectionCountdown = sp.getBoolean(KEY_INSPECTION, true);
        timerStart = sp.getBoolean(KEY_START, true);
        timerStop = sp.getBoolean(KEY_STOP, true);
        volume = Math.max(0, Math.min(100, sp.getInt(KEY_VOLUME, 80)));
    }

    public static void reset() {
        inspectionCountdown = true;
        timerStart = true;
        timerStop = true;
        volume = 80;
    }
}
