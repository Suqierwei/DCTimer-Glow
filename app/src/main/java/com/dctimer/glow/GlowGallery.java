package com.dctimer.glow;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.SparseArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.widget.TextViewCompat;
import com.dctimer.R;
import java.util.ArrayList;
import java.util.List;

/**
 * Visual and audio previews stay local to this dialog until the user presses Apply.
 * The album has ten IP tabs plus the original Glow family; each tab builds a compact
 * three-column tile grid, so 47 themes remain comfortable to browse on a phone.
 */
public final class GlowGallery {
    public interface Apply { void choose(int id, boolean replaceTypography); }

    private final Context c;
    private final String[] names, tones, families;
    private final SparseArray<LinearLayout> choices = new SparseArray<>();
    private final SparseArray<TextView> labels = new SparseArray<>();
    private final GlowBackdropView preview;
    private final TextView digits, formula, details, title;
    private final Button play;
    private final CheckBox replace;
    private final LinearLayout grid, tabs;
    private final AlertDialog dialog;
    private final GlowSoundPlayer player;
    private final Runnable endTone;
    private int selected;
    private int activeFamily;

    private int dp(int n) { return Math.round(c.getResources().getDisplayMetrics().density * n); }
    private LinearLayout column() {
        LinearLayout v = new LinearLayout(c);
        v.setOrientation(LinearLayout.VERTICAL);
        return v;
    }
    private TextView label(int size) {
        AppCompatTextView v = new AppCompatTextView(c);
        v.setTextSize(size);
        v.setGravity(Gravity.CENTER);
        return v;
    }
    private GradientDrawable panel(int fill, int stroke) {
        GradientDrawable surface = new GradientDrawable();
        surface.setCornerRadius(dp(13));
        surface.setColor(fill);
        if (stroke != 0) surface.setStroke(dp(2), stroke);
        return surface;
    }
    private GradientDrawable chip(int fill, int stroke) {
        GradientDrawable surface = new GradientDrawable();
        surface.setCornerRadius(dp(18));
        surface.setColor(fill);
        if (stroke != 0) surface.setStroke(dp(1), stroke);
        return surface;
    }
    private static String shortName(String full) {
        int at = full.indexOf('·');
        return at >= 0 ? full.substring(at + 1).trim() : full;
    }

    public GlowGallery(Context context, Apply callback) {
        c = context;
        names = c.getResources().getStringArray(R.array.opt_glow_preset);
        tones = c.getResources().getStringArray(R.array.glow_instruments);
        families = c.getResources().getStringArray(R.array.glow_families);
        selected = GlowTheme.clamp(GlowTheme.preset, 0, GlowTheme.PRESET_COUNT - 1);
        activeFamily = GlowSet.of(selected).family();

        ScrollView scroll = new ScrollView(c);
        LinearLayout body = column();
        body.setPadding(dp(12), dp(12), dp(12), dp(6));
        scroll.addView(body);

        preview = new GlowBackdropView(c);
        body.addView(preview, new LinearLayout.LayoutParams(-1, dp(153)));
        LinearLayout sample = column();
        sample.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams pp = new FrameLayout.LayoutParams(-1, -1);
        pp.rightMargin = dp(72);
        pp.leftMargin = dp(5);
        preview.addView(sample, pp);
        title = label(15);
        title.setMaxLines(2);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        sample.addView(title, new LinearLayout.LayoutParams(-1, dp(41)));
        formula = label(13);
        formula.setMaxLines(1);
        formula.setText("R U2 F′ L U′ B2");
        sample.addView(formula, new LinearLayout.LayoutParams(-1, dp(24)));
        digits = label(40);
        digits.setMaxLines(1);
        digits.setText("12.345");
        sample.addView(digits, new LinearLayout.LayoutParams(-1, dp(62)));

        LinearLayout soundRow = new LinearLayout(c);
        soundRow.setGravity(Gravity.CENTER_VERTICAL);
        body.addView(soundRow);
        details = label(12);
        details.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        details.setPadding(dp(4), 0, 0, 0);
        soundRow.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
        play = new Button(c);
        play.setAllCaps(false);
        play.setTextSize(13);
        play.setText(GlowSound.volume == 0 ? R.string.glow_muted : R.string.glow_hear);
        play.setEnabled(GlowSound.volume > 0);
        soundRow.addView(play, new LinearLayout.LayoutParams(-2, dp(48)));
        player = new GlowSoundPlayer(c, GlowTheme.preset);
        endTone = player::playTimerStop;
        play.setOnClickListener(v -> {
            play.removeCallbacks(endTone);
            player.select(selected);
            player.playTimerStart();
            play.postDelayed(endTone, 650);
        });

        HorizontalScrollView familyScroll = new HorizontalScrollView(c);
        familyScroll.setHorizontalScrollBarEnabled(false);
        familyScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        tabs = new LinearLayout(c);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(0, dp(2), dp(6), dp(2));
        familyScroll.addView(tabs);
        body.addView(familyScroll, new LinearLayout.LayoutParams(-1, dp(44)));

        grid = column();
        body.addView(grid);
        buildTabs();
        rebuildGrid();

        replace = new CheckBox(c);
        replace.setText(R.string.glow_use_typography);
        replace.setTextSize(13);
        replace.setMinHeight(dp(48));
        body.addView(replace);
        TextView hint = new TextView(c);
        hint.setText(R.string.glow_keep_custom);
        hint.setTextSize(12);
        hint.setPadding(dp(4), 0, dp(4), dp(4));
        body.addView(hint);

        dialog = new com.dctimer.activity.GlassDialogBuilder(c).setView(scroll)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.background_apply, (d, which) -> callback.choose(selected, replace.isChecked()))
                .create();
        dialog.setOnDismissListener(d -> { play.removeCallbacks(endTone); player.release(); });
        select(selected);
    }

    private void buildTabs() {
        for (int f = 0; f < families.length; f++) {
            final int family = f;
            TextView tab = label(12);
            tab.setText(families[f]);
            tab.setSingleLine(true);
            tab.setPadding(dp(12), 0, dp(12), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(34));
            lp.rightMargin = dp(6);
            tabs.addView(tab, lp);
            tab.setOnClickListener(v -> {
                if (activeFamily == family) return;
                activeFamily = family;
                rebuildGrid();
                styleTabs();
                select(selected);
            });
        }
        styleTabs();
    }

    private void styleTabs() {
        GlowSet s = GlowSet.of(selected);
        for (int i = 0; i < tabs.getChildCount(); i++) {
            TextView tab = (TextView) tabs.getChildAt(i);
            boolean on = i == activeFamily;
            tab.setBackground(chip(on ? s.paper : 0x00000000, on ? s.accent : 0));
            tab.setTextColor(on ? s.accent : 0xFF6B7280);
            tab.setTypeface(on ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            tab.setSelected(on);
        }
    }

    private void rebuildGrid() {
        grid.removeAllViews();
        choices.clear();
        labels.clear();
        List<Integer> ids = new ArrayList<>();
        for (int id = 0; id < names.length; id++) if (GlowSet.of(id).family() == activeFamily) ids.add(id);
        for (int start = 0; start < ids.size(); start += 3) {
            LinearLayout row = new LinearLayout(c);
            for (int col = 0; col < 3; col++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                if (start + col < ids.size()) row.addView(tile(ids.get(start + col)), lp);
                else row.addView(new View(c), lp);
            }
            grid.addView(row);
        }
    }

    private View tile(int id) {
        LinearLayout v = column();
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(4), dp(5), dp(4), dp(5));
        choices.put(id, v);
        if (id != 0) {
            ImageView thumb = new ImageView(c);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumb.setImageBitmap(GlowBackdropView.decode(c, GlowSet.of(id).art("cover")));
            v.addView(thumb, new LinearLayout.LayoutParams(-1, dp(66)));
        }
        TextView text = label(12);
        text.setText(shortName(names[id]));
        text.setMaxLines(2);
        v.addView(text, new LinearLayout.LayoutParams(-1, dp(38)));
        labels.put(id, text);
        v.setContentDescription(names[id]);
        v.setFocusable(true);
        v.setOnClickListener(view -> {
            select(id);
            styleTabs();
        });
        return v;
    }

    private void select(int id) {
        selected = GlowTheme.clamp(id, 0, GlowTheme.PRESET_COUNT - 1);
        GlowSet s = GlowSet.of(selected);
        preview.setPreset(selected);
        play.removeCallbacks(endTone);
        player.select(selected);
        play.setBackgroundDrawable(panel(s.paper, 0));
        play.setTextColor(s.accent);
        details.setText(tones[selected] + "  ·  " + s.timerSp + " / " + s.moveSp + " sp");
        title.setText(names[selected]);
        title.setTextColor(s.accent);
        digits.setTypeface(GlowTheme.typeface(c, s.timerFace));
        digits.setTextColor(s.ink);
        formula.setTextColor(s.ink);
        formula.setTypeface(GlowTheme.typeface(c, s.moveFace));
        formula.setTextSize(s.moveSp * .68f);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            digits.setLetterSpacing(s.timerTracking);
            formula.setLetterSpacing(s.moveTracking);
        }
        TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(digits, 14, s.timerSp / 2, 1, TypedValue.COMPLEX_UNIT_SP);
        for (int n = 0; n < choices.size(); n++) {
            int choiceId = choices.keyAt(n);
            GlowSet entry = GlowSet.of(choiceId);
            LinearLayout choice = choices.valueAt(n);
            TextView text = labels.get(choiceId);
            choice.setSelected(choiceId == selected);
            choice.setBackgroundDrawable(panel(entry.paper, choiceId == selected ? entry.accent : 0));
            if (text != null) {
                text.setTextColor(entry.ink);
                text.setTypeface(choiceId == selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            }
        }
    }

    public void show() { dialog.show(); }
    public void dismiss() { dialog.dismiss(); }
}
