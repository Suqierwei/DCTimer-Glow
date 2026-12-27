package com.dctimer.glow;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;

/**
 * Built-in launcher icon switching through manifest activity aliases.
 *
 * Android has no API for a regular app to write an arbitrary runtime bitmap
 * into its package icon. Bundled icons can still be switched by enabling the
 * matching LAUNCHER alias with PackageManager. Uploaded icons remain in-app /
 * pinned-shortcut icons handled by GlowIconManager.
 */
public final class GlowLauncherIconManager {
    /** Id 0 is the crystal cube; ids 1–46 correspond to their theme cover. */
    public static final int BUILTIN_COUNT = 47;
    private static final String PREF_KEY = "glow_launcher_icon";
    private static final String COMPONENT_PREFIX = "com.dctimer.activity.LauncherGlow";
    private static final String[] COMPONENT_SUFFIX = buildSuffixes();

    private static String[] buildSuffixes() {
        String[] suffixes = new String[BUILTIN_COUNT];
        suffixes[0] = "Cube";
        for (int i = 1; i < BUILTIN_COUNT; i++) suffixes[i] = "Theme" + i;
        return suffixes;
    }

    private GlowLauncherIconManager() {
    }

    public static int activeIndex(Context context) {
        int index = context.getSharedPreferences("dctimer", Context.MODE_PRIVATE)
                .getInt(PREF_KEY, 0);
        return index >= 0 && index < BUILTIN_COUNT ? index : 0;
    }

    public static boolean apply(Context context, int index) {
        if (index < 0 || index >= BUILTIN_COUNT) return false;
        PackageManager manager = context.getPackageManager();
        SharedPreferences preferences = context.getSharedPreferences("dctimer", Context.MODE_PRIVATE);
        try {
            // Enable the destination first so the launcher never has zero active aliases.
            manager.setComponentEnabledSetting(component(context, index),
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
            for (int i = 0; i < BUILTIN_COUNT; i++) {
                if (i == index) continue;
                manager.setComponentEnabledSetting(component(context, i),
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
            }
        } catch (RuntimeException | LinkageError error) {
            return false;
        }
        preferences.edit().putInt(PREF_KEY, index).apply();
        return true;
    }

    private static ComponentName component(Context context, int index) {
        return new ComponentName(context.getPackageName(), COMPONENT_PREFIX + COMPONENT_SUFFIX[index]);
    }

    /** Preview badge for the drawer; the launcher itself resolves the alias icon from resources. */
    public static Bitmap drawerBadge(Context context, int index) {
        if (index <= 0) return null;
        return GlowBackdropView.decode(context, "themes/cover_" + index + ".webp");
    }
}
