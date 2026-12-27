package com.dctimer.model;

import com.dctimer.util.CubeOrientation;
import cs.min2phase.CubieCube;
import cs.min2phase.Util;

/** A snapshot of the displayed 3x3 scramble. Never mutates the timer or BLE cube. */
public final class ScramblePlayback {
    private static final int BEAT = 650;
    private final int[] moves;
    private final String[] states;
    private int from, target;
    private float elapsed;
    private boolean running, continuous;

    public ScramblePlayback(String[] tokens, CubeOrientation orientation, int start) {
        moves = new int[tokens.length];
        states = new String[tokens.length + 1];
        CubieCube cube = new CubieCube();
        states[0] = orientation.transformFaceletColors(Util.toFaceCube(cube));
        for (int i = 0; i < tokens.length; i++) {
            String t = tokens[i];
            int face = t.isEmpty() ? -1 : "URFDLB".indexOf(t.charAt(0));
            int power = t.length() == 1 ? 0 : t.endsWith("2") ? 1 : t.endsWith("'") ? 2 : -1;
            if (face < 0 || power < 0 || t.length() > 2) throw new IllegalArgumentException(t);
            moves[i] = face * 3 + power;
            cube = cube.move(moves[i]);
            states[i + 1] = orientation.transformFaceletColors(Util.toFaceCube(cube));
        }
        seek(start < 0 ? moves.length : start);
    }

    public int position() { return target; }
    public boolean running() { return running; }
    public boolean playing() { return running && continuous; }
    public boolean ended() { return from == target && target == moves.length; }
    public String state() { return states[target]; }
    public String source() { return states[from]; }
    public int move() { return from == target ? -1 : moves[Math.min(from, target)]; }
    private int duration() { return move() % 3 == 1 ? 420 : 280; }

    /** Signed so an undo retraces the turn, including 180-degree turns. */
    public float fraction() {
        if (from == target) return 0;
        float fraction = Math.min(1, elapsed / duration());
        return (target - from) * fraction;
    }

    public void seek(int step) {
        from = target = Math.max(0, Math.min(moves.length, step));
        running = continuous = false;
        elapsed = 0;
    }

    public void step(int direction) {
        seek(target);
        int next = target + Integer.signum(direction);
        if (next < 0 || next > moves.length || next == target) return;
        target = next;
        running = true;
    }

    public void pause() { running = false; }

    public void play() {
        if (moves.length == 0) return;
        if (ended()) seek(0);
        if (from == target && !continuous) step(1);
        running = continuous = true;
    }

    /** Advance one clock, never skip an unseen step after a stalled UI frame. */
    public void advance(float millis, boolean reduceMotion) {
        if (!running) return;
        // A blocked frame can span multiple beats. Show the current result first
        // instead of starting another turn in the same frame.
        if (from != target && millis >= BEAT) elapsed = duration();
        else elapsed += Math.max(0, millis);
        if (from != target && (reduceMotion || elapsed >= duration())) {
            from = target;
            if (!continuous || ended()) {
                seek(target);
                return;
            }
        }
        if (elapsed >= BEAT) {
            target++;
            elapsed = Math.min(32, elapsed - BEAT);
            if (reduceMotion) advance(0, true);
        }
    }
}
