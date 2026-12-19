package com.dctimer.glow;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.widget.TextViewCompat;
import android.util.TypedValue;
import com.dctimer.R;

/** Visual and audio previews are local to this dialog until the user presses Apply. */
public final class GlowGallery {
    public interface Apply { void choose(int id, boolean replaceTypography); }
    private final Context c;
    private final String[] names, tones;
    private final LinearLayout[] choices=new LinearLayout[GlowTheme.PRESET_COUNT];
    private final TextView[] labels=new TextView[GlowTheme.PRESET_COUNT];
    private final GlowBackdropView preview;
    private final TextView digits, formula, details, title;
    private final Button play;
    private final CheckBox replace;
    private final AlertDialog dialog;
    private final GlowSoundPlayer player;
    private final Runnable endTone;
    private int selected;

    private int dp(int n) { return Math.round(c.getResources().getDisplayMetrics().density*n); }
    private LinearLayout column() {
        LinearLayout v=new LinearLayout(c);
        v.setOrientation(LinearLayout.VERTICAL);
        return v;
    }
    private TextView label(int size) {
        AppCompatTextView v=new AppCompatTextView(c);
        v.setTextSize(size);
        v.setGravity(Gravity.CENTER);
        return v;
    }
    private GradientDrawable panel(int fill,int stroke) {
        GradientDrawable surface=new GradientDrawable();
        surface.setCornerRadius(dp(13));
        surface.setColor(fill);
        if (stroke!=0) surface.setStroke(dp(2),stroke);
        return surface;
    }

    public GlowGallery(Context context, Apply callback) {
        c=context;
        names=c.getResources().getStringArray(R.array.opt_glow_preset);
        tones=c.getResources().getStringArray(R.array.glow_instruments);
        ScrollView scroll=new ScrollView(c);
        LinearLayout body=column();
        body.setPadding(dp(12),dp(12),dp(12),dp(6));
        scroll.addView(body);
        preview=new GlowBackdropView(c);
        body.addView(preview,new LinearLayout.LayoutParams(-1,dp(153)));
        LinearLayout sample=column();
        sample.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams pp=new FrameLayout.LayoutParams(-1,-1);
        pp.rightMargin=dp(72);
        pp.leftMargin=dp(5);
        preview.addView(sample,pp);
        title=label(15);
        title.setMaxLines(2);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        sample.addView(title,new LinearLayout.LayoutParams(-1,dp(41)));
        formula=label(13);
        formula.setMaxLines(1);
        formula.setText("R U2 F′ L U′ B2");
        sample.addView(formula,new LinearLayout.LayoutParams(-1,dp(24)));
        digits=label(40);
        digits.setMaxLines(1);
        digits.setText("12.345");
        sample.addView(digits,new LinearLayout.LayoutParams(-1,dp(62)));
        LinearLayout soundRow=new LinearLayout(c);
        soundRow.setGravity(Gravity.CENTER_VERTICAL);
        body.addView(soundRow);
        details=label(12);
        details.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        details.setPadding(dp(4),0,0,0);
        soundRow.addView(details,new LinearLayout.LayoutParams(0,-2,1));
        play=new Button(c);
        play.setAllCaps(false);
        play.setTextSize(13);
        play.setText(GlowSound.volume==0 ? R.string.glow_muted : R.string.glow_hear);
        play.setEnabled(GlowSound.volume>0);
        soundRow.addView(play,new LinearLayout.LayoutParams(-2,dp(48)));
        player=new GlowSoundPlayer(c,GlowTheme.preset);
        endTone=player::playTimerStop;
        play.setOnClickListener(v->{
            play.removeCallbacks(endTone);
            player.playTimerStart();
            play.postDelayed(endTone,650);
        });
        for(int row=0;row<2;row++) {
            LinearLayout strip=new LinearLayout(c);
            body.addView(strip);
            for(int col=0;col<3;col++) {
                int id=row*3+col+1;
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
                lp.setMargins(dp(3),dp(3),dp(3),dp(3));
                strip.addView(tile(id),lp);
            }
        }
        body.addView(tile(0),new LinearLayout.LayoutParams(-1,dp(48)));
        replace=new CheckBox(c);
        replace.setText(R.string.glow_use_typography);
        replace.setTextSize(13);
        replace.setMinHeight(dp(48));
        body.addView(replace);
        TextView hint=new TextView(c);
        hint.setText(R.string.glow_keep_custom);
        hint.setTextSize(12);
        hint.setPadding(dp(4),0,dp(4),0);
        body.addView(hint);
        dialog=new AlertDialog.Builder(c).setView(scroll).setNegativeButton(R.string.btn_cancel,null)
                .setPositiveButton(R.string.background_apply,(d,which)->callback.choose(selected,replace.isChecked())).create();
        dialog.setOnDismissListener(d->{play.removeCallbacks(endTone);player.release();});
        select(GlowTheme.preset);
    }

    private View tile(int id) {
        LinearLayout v=column();
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(4),dp(5),dp(4),dp(5));
        choices[id]=v;
        if(id!=0) {
            ImageView thumb=new ImageView(c);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumb.setImageBitmap(GlowBackdropView.decode(c,GlowSet.of(id).art("cover")));
            v.addView(thumb,new LinearLayout.LayoutParams(-1,dp(66)));
        }
        labels[id]=label(12);
        labels[id].setText(names[id].substring(names[id].lastIndexOf('·')+1).trim());
        labels[id].setMaxLines(2);
        v.addView(labels[id],new LinearLayout.LayoutParams(-1,dp(36)));
        v.setContentDescription(names[id]);
        v.setFocusable(true);
        v.setOnClickListener(view->select(id));
        return v;
    }

    private void select(int id) {
        selected=id;
        GlowSet s=GlowSet.of(id);
        preview.setPreset(id);
        play.removeCallbacks(endTone);
        player.select(id);
        play.setBackgroundDrawable(panel(s.paper,0));
        play.setTextColor(s.accent);
        details.setText(tones[id]+"  ·  "+s.timerSp+" / "+s.moveSp+" sp");
        title.setText(names[id]);
        title.setTextColor(s.accent);
        digits.setTypeface(GlowTheme.typeface(c,s.timerFace));
        digits.setTextColor(s.ink);
        TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(digits,14,s.timerSp/2,1,TypedValue.COMPLEX_UNIT_SP);
        formula.setTextColor(s.ink);
        formula.setTypeface(GlowTheme.typeface(c,s.moveFace));
        formula.setTextSize(s.moveSp*.68f);
        for(int n=0;n<choices.length;n++) {
            GlowSet entry=GlowSet.of(n);
            choices[n].setSelected(id==n);
            choices[n].setBackgroundDrawable(panel(entry.paper,n==id?entry.accent:0));
            labels[n].setTextColor(entry.ink);
            labels[n].setTypeface(n==id?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
        }
    }
    public void show() { dialog.show(); }
    public void dismiss() { dialog.dismiss(); }
}
