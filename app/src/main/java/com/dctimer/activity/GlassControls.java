package com.dctimer.activity;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import com.dctimer.R;

final class GlassControls {
    static final int ID=0x300041;
    static final String[] KEYS={"liquid.tint","liquid.blur","liquid.lens"};
    static final String[] FLAGS={"studio.glass","liquid.nav","liquid.stats","liquid.selector"};
    static final int[][] PRESETS={{29,5,87},{17,2,96},{64,20,23},{65,0,0}};
    static boolean clear(View v){
        SharedPreferences sp=v.getContext().getSharedPreferences("dctimer",0);
        return sp.getBoolean("liquid.clear",true) && sp.getInt("liquid.mode",0)!=3;
    }
    static int parameter(SharedPreferences sp,int i){return sp.getInt(KEYS[i],PRESETS[0][i]);}
    static void show(MainActivity a,SharedPreferences sp,Runnable refresh){
        float dp=a.getResources().getDisplayMetrics().density;
        int pad=Math.round(dp*20);ScrollView scroll=new ScrollView(a);
        LinearLayout body=new LinearLayout(a);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(pad,0,pad,pad);scroll.addView(body);
        int[] labels={R.string.liquid_enable,R.string.liquid_nav,R.string.liquid_stats,R.string.liquid_selector};
        CheckBox[] checks=new CheckBox[4];
        for(int i=0;i<4;i++){CheckBox box=new CheckBox(a);checks[i]=box;box.setText(labels[i]);box.setChecked(sp.getBoolean(FLAGS[i],true));body.addView(box);}
        TextView hint=new TextView(a);hint.setText(R.string.liquid_preset);body.addView(hint);
        LinearLayout strip=new LinearLayout(a);body.addView(strip);String[] modes=a.getResources().getStringArray(R.array.liquid_modes);
        int[] titles={R.string.liquid_tint,R.string.liquid_blur,R.string.liquid_lens};SeekBar[] sliders=new SeekBar[3];
        GlassStudy study=new GlassStudy(a,sliders);
        body.addView(study,0,new LinearLayout.LayoutParams(-1,(int)(118*dp)));
        CheckBox digits=new CheckBox(a);digits.setText(R.string.crystal_digits);digits.setChecked(sp.getBoolean("liquid.digits",true));body.addView(digits,5);
        CheckBox clear=new CheckBox(a);clear.setText(R.string.clear_material);
        clear.setChecked(sp.getBoolean("liquid.clear",true));body.addView(clear,2);
        study.clear=clear.isChecked();clear.setOnCheckedChangeListener((v,b)->{study.clear=b;study.refresh();});
        int[] active={sp.getInt("liquid.mode",0)};
        for(int i=0;i<3;i++){
            final int k=i;TextView text=new TextView(a);body.addView(text);SeekBar bar=new com.dctimer.widget.LiquidSeekBar(a);sliders[i]=bar;bar.setMax(i==1?24:100);bar.setContentDescription(a.getString(titles[i]));body.addView(bar,-1,(int)(42*dp));
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
                public void onProgressChanged(SeekBar b,int n,boolean user){study.refresh();text.setText(a.getString(titles[k])+"   "+n+(k==1?" dp":"%"));if(user){active[0]=-1;for(int j=0;j<strip.getChildCount();j++)strip.getChildAt(j).setAlpha(1f);}}
                public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}
            });int value=parameter(sp,i);text.setText(a.getString(titles[i])+"   "+value+(i==1?" dp":"%"));bar.setProgress(value);
        }
        for(int i=0;i<4;i++){int k=i;Button button=new Button(a);button.setText(modes[i]);button.setTextSize(12);button.setMinWidth(0);button.setAllCaps(false);button.setPadding(0,0,0,0);button.setAlpha(active[0]==i||active[0]<0?1f:.63f);strip.addView(button,new LinearLayout.LayoutParams(0,-2,1));
            button.setOnClickListener(v->{active[0]=k;clear.setChecked(k<2);checks[0].setChecked(true);for(int j=0;j<3;j++)sliders[j].setProgress(PRESETS[k][j]);for(int j=0;j<4;j++)strip.getChildAt(j).setAlpha(j==k?1f:.63f);});}
        TextView info=new TextView(a);info.setText(R.string.liquid_note);info.setTextSize(12);body.addView(info);
        new GlassDialogBuilder(a).setTitle(R.string.liquid_title).setView(scroll).setNegativeButton(android.R.string.cancel,null).setPositiveButton(android.R.string.ok,(d,n)->{
            SharedPreferences.Editor edit=sp.edit().putInt("liquid.mode",active[0]);
            for(int i=0;i<4;i++)edit.putBoolean(FLAGS[i],checks[i].isChecked());
            for(int i=0;i<3;i++)edit.putInt(KEYS[i],sliders[i].getProgress());edit.putBoolean("liquid.clear",clear.isChecked()).putBoolean("liquid.digits",digits.isChecked()).apply();refresh.run();}).show();
    }
}
