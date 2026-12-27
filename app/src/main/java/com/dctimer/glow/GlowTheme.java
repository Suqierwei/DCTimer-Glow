package com.dctimer.glow;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.SparseArray;
import android.widget.TextView;

import com.dctimer.APP;

/**
 * DCTimer Glow customisation model. All values live in the same "dctimer"
 * SharedPreferences file as the original timer settings so reset/backup paths
 * stay in one place.
 */
public final class GlowTheme {
    public static final int PRESET_CLASSIC = 0;
    public static final int PRESET_AKU_MUSUME = 1;
    public static final int PRESET_AKU_MESHITSUKAI = 2;
    public static final int PRESET_AKAHITOHA = 3;
    public static final int PRESET_MIKU = 4;
    public static final int PRESET_DEEP_SEA = 5;
    public static final int PRESET_ROMEO = 6;
    /** Original 7 sets (0–6) plus 40 crossover sets (7–46). */
    public static final int PRESET_COUNT = 47;
    public static final int PRESET_CROSSOVER_START = 7;

    public static final int BG_PRESET = 0;
    public static final int BG_IMAGE = 1;
    public static final int BG_VIDEO = 2;

    public static final int FONT_COUNT = 8;
    public static final int FONT_FREDOKA = 6;
    public static final int FONT_ZCOOL = 7;

    public static final String KEY_PRESET = "glow_preset";
    public static final String KEY_BG_KIND = "glow_bg_kind";
    public static final String KEY_VIDEO_URI = "glow_video_uri";
    public static final String KEY_TIMER_COLOR = "glow_timer_color";
    public static final String KEY_TIMER_ALPHA = "glow_timer_alpha";
    public static final String KEY_FORMULA_FONT = "glow_formula_font";
    public static final String KEY_FORMULA_COLOR = "glow_formula_color";
    public static final String KEY_FORMULA_ALPHA = "glow_formula_alpha";
    public static final String KEY_ICON = "glow_custom_icon";

    public static final String[] FONT_ASSETS = {
            null, null, null, "Ds.ttf", "Df.ttf", "lcd.ttf",
            "Fredoka.ttf", "ZCOOLKuaiLe-Regular.ttf"
    };

    public static int preset = PRESET_MIKU;
    public static int bgKind = BG_PRESET;
    public static String videoUri = "";
    /** 0 means "follow the normal text colour". */
    public static int timerColor = 0;
    /** 0..100, 100 is fully opaque. */
    public static int timerAlpha = 100;
    /** -1 keeps the original monoFont toggle behaviour. */
    public static int formulaFont = -1;
    /** 0 means "follow the normal text colour". */
    public static int formulaColor = 0;
    /** 0..100, 100 is fully opaque. */
    public static int formulaAlpha = 100;
    public static boolean customIcon = false;

    private static final SparseArray<Typeface> TYPEFACES = new SparseArray<>();

    private GlowTheme() {
    }

    public static void load(SharedPreferences sp) {
        preset = clamp(sp.getInt(KEY_PRESET, PRESET_MIKU), 0, PRESET_COUNT - 1);
        int storedKind = sp.getInt(KEY_BG_KIND, -1);
        if (storedKind < 0) {
            boolean legacyImage = !APP.useBgcolor && ((APP.picUri != null && APP.picUri.length() > 0)
                    || (APP.picPath != null && APP.picPath.length() > 0));
            bgKind = legacyImage ? BG_IMAGE : BG_PRESET;
        } else {
            bgKind = clamp(storedKind, BG_PRESET, BG_VIDEO);
        }
        videoUri = sp.getString(KEY_VIDEO_URI, "");
        int storedTimerColor = sp.getInt(KEY_TIMER_COLOR, 0);
        timerColor = storedTimerColor == 0 ? 0 : storedTimerColor | 0xFF000000;
        timerAlpha = clamp(sp.getInt(KEY_TIMER_ALPHA, 100), 0, 100);
        formulaFont = clamp(sp.getInt(KEY_FORMULA_FONT, -1), -1, FONT_COUNT - 1);
        int storedFormulaColor = sp.getInt(KEY_FORMULA_COLOR, 0);
        formulaColor = storedFormulaColor == 0 ? 0 : storedFormulaColor | 0xFF000000;
        formulaAlpha = clamp(sp.getInt(KEY_FORMULA_ALPHA, 100), 0, 100);
        customIcon = sp.getBoolean(KEY_ICON, false);
        applyTypeDefaults(sp);
    }

    public static boolean artworkVisible() {
        return isAnimePreset() && !hasVideoBackground() && !hasImageBackground();
    }

    private static boolean customInterfaceInk;

    public static void refreshInk(SharedPreferences sp) {
        boolean night = (APP.uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        customInterfaceInk = sp.contains(night ? "cl6" : "cl1");
    }

    public static int ink() {
        return artworkVisible() && !customInterfaceInk ? GlowSet.active().ink : APP.getTextColor();
    }

    public static int formulaTypeface(SharedPreferences sp) {
        if (formulaFont >= 0) return formulaFont;
        if (APP.monoFont) return 0;
        return sp.contains(KEY_FORMULA_FONT) || sp.contains("monoscr") ? 2 : GlowSet.active().moveFace;
    }

    public static void applyTypeDefaults(SharedPreferences sp) {
        GlowSet set = GlowSet.active();
        APP.timerFont = clamp(sp.getInt("tfont",set.timerFace),0,FONT_COUNT-1);
        APP.timerSize = clamp(sp.getInt("ttsize",set.timerSp),30,160);
        APP.scrambleSize = clamp(sp.getInt("stsize",set.moveSp),12,72);
        refreshInk(sp);
    }

    public static void reset() {
        preset = PRESET_MIKU;
        bgKind = BG_PRESET;
        videoUri = "";
        timerColor = 0;
        timerAlpha = 100;
        formulaFont = -1;
        formulaColor = 0;
        formulaAlpha = 100;
        customIcon = false;
    }

    public static boolean isAnimePreset() {
        return preset != PRESET_CLASSIC;
    }

    public static boolean isMikuPreset() {
        return preset >= PRESET_AKU_MUSUME && preset < PRESET_COUNT;
    }

    public static boolean hasVideoBackground() {
        return bgKind == BG_VIDEO && !APP.useBgcolor && videoUri != null && videoUri.length() > 0;
    }

    public static boolean hasImageBackground() {
        return bgKind == BG_IMAGE && !APP.useBgcolor && ((APP.picUri != null && APP.picUri.length() > 0)
                || (APP.picPath != null && APP.picPath.length() > 0));
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Applies the requested alpha while preserving the RGB channels. */
    public static int withAlpha(int color, int percent) {
        int alpha = Math.round(255f * clamp(percent, 0, 100) / 100f);
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    /**
     * Timer state colours (green ready, red/yellow pre-hold) stay as visual
     * timing cues; ordinary timer text is replaced by the user's custom colour.
     */
    public static int resolveTimerColor(int requestedColor) {
        int color = requestedColor;
        if (requestedColor == APP.getTextColor()) {
            color = timerColor != 0 ? timerColor : ink();
        }
        return withAlpha(color, timerAlpha);
    }

    public static int resolvedFormulaColor() {
        int base = formulaColor != 0 ? formulaColor : ink();
        return withAlpha(base, formulaAlpha);
    }

    public static int displayTimerColor() {
        int base = timerColor != 0 ? timerColor : ink();
        return withAlpha(base, timerAlpha);
    }

    public static Typeface typeface(Context context, int index) {
        int safe = clamp(index, 0, FONT_COUNT - 1);
        Typeface cached = TYPEFACES.get(safe);
        if (cached != null) return cached;
        Typeface typeface;
        try {
            switch (safe) {
                case 0:
                    typeface = Typeface.create("monospace", Typeface.NORMAL);
                    break;
                case 1:
                    typeface = Typeface.create("serif", Typeface.NORMAL);
                    break;
                case 2:
                    typeface = Typeface.create("sans-serif", Typeface.NORMAL);
                    break;
                default:
                    typeface = Typeface.createFromAsset(context.getAssets(), FONT_ASSETS[safe]);
                    break;
            }
        } catch (Exception | OutOfMemoryError ignored) {
            typeface = Typeface.create("sans-serif", Typeface.NORMAL);
        }
        TYPEFACES.put(safe, typeface);
        return typeface;
    }

    public static void applyTimerFont(Context context, TextView timer, TextView phase, int index) {
        Typeface typeface = typeface(context, index);
        timer.setTypeface(typeface);
        if (phase != null) phase.setTypeface(typeface);
    }

    /** Per-set glyph tracking; API 21+, while older devices keep the natural spacing. */
    public static void applyTracking(TextView timer, TextView formula) {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.LOLLIPOP) return;
        GlowSet set = GlowSet.active();
        if (timer != null) timer.setLetterSpacing(set.timerTracking);
        if (formula != null) formula.setLetterSpacing(set.moveTracking);
    }

    public static String hexColor(int color) {
        if (color == 0) return "";
        return String.format("#%06X", color & 0x00FFFFFF);
    }
}
