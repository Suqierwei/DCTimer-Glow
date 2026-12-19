package com.dctimer.glow;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioManager;
import android.media.SoundPool;
import android.util.Log;
import java.io.IOException;

/** Each pool owns one small bank. Changing a bank releases all of its streams. */
@SuppressWarnings("deprecation")
public final class GlowSoundPlayer {
    private static final String[] NAMES = {"inspection_start", "inspection_tick", "inspection_urgent",
            "inspection_timeout", "timer_start", "timer_stop"};
    private static final float[] GAIN = {.61f,.45f,.77f,.72f,.81f,.68f};
    private final Context context;
    private final int[] sound = new int[6], streams = new int[6];
    private SoundPool pool;
    private int bank = -1;

    public GlowSoundPlayer(Context c) { this(c, GlowTheme.preset); }
    public GlowSoundPlayer(Context c, int id) {
        context=c.getApplicationContext();
        select(id);
    }

    public synchronized void select(int id) {
        if (id == bank && pool != null) return;
        release();
        bank = id;
        try {
            pool = new SoundPool(4, AudioManager.STREAM_MUSIC, 0);
            for (int i=0; i<sound.length; i++) {
                String path=GlowSet.of(id).bank()+NAMES[i]+".wav";
                try (AssetFileDescriptor fd=context.getAssets().openFd(path)) {
                    sound[i]=pool.load(fd,1);
                } catch (IOException e) { Log.w("Glow", "Cue unavailable: "+path,e); }
            }
        } catch (RuntimeException e) { Log.w("Glow", "Audio unavailable",e); release(); }
    }

    public void playInspectionStart() { play(0); }
    public void playInspectionTick(boolean urgent) { play(urgent?2:1); }
    public void playInspectionTimeout() { play(3); }
    public void playTimerStart() { play(4); }
    public void playTimerStop() { play(5); }
    private float gain(int i) { return GAIN[i]*GlowSound.volume/100f; }

    private synchronized void play(int i) {
        if (pool == null || sound[i] == 0 || GlowSound.volume == 0) return;
        if (i >= 4) {
            for (int stream : streams) if (stream != 0) pool.stop(stream);
        }
        streams[i] = pool.play(sound[i],gain(i),gain(i),1,0,1f);
    }

    public synchronized void refreshVolume() {
        if (pool != null) for (int i=0; i<streams.length; i++)
            if (streams[i]!=0) pool.setVolume(streams[i],gain(i),gain(i));
    }

    public synchronized void release() {
        if (pool != null) pool.release();
        pool=null;
        java.util.Arrays.fill(sound,0);
        java.util.Arrays.fill(streams,0);
    }
}
