package com.dctimer.glow;

/** The IDs are persisted: keep the 2.4.5 album order across upgrades. */
public final class GlowSet {
    public final int id, paper, ink, accent, timerFace, timerSp, moveFace, moveSp;

    private GlowSet(int n, int paper, int ink, int accent, int font, int size, int moves, int moveSize) {
        id = n;
        this.paper = paper;
        this.ink = ink;
        this.accent = accent;
        timerFace = font;
        timerSp = size;
        moveFace = moves;
        moveSp = moveSize;
    }

    private static final GlowSet[] SETS = {
        new GlowSet(0, 0xfff7f8fa, 0xff222933, 0xff465e80, 3,60,2,18),
        new GlowSet(1, 0xffffedd3, 0xff442619, 0xff804009, 1,74,1,20),
        new GlowSet(2, 0xffe1e6f6, 0xff1f284a, 0xff324477, 0,68,0,18),
        new GlowSet(3, 0xffffe5df, 0xff53202a, 0xff8d2534, 7,70,2,21),
        new GlowSet(4, 0xffe2f8f6, 0xff053c45, 0xff00645e, 6,80,6,21),
        new GlowSet(5, 0xffc3eafa, 0xff071d3d, 0xff093965, 5,82,0,19),
        new GlowSet(6, 0xffffe5ee, 0xff48132e, 0xff8a244b, 1,72,1,19)
    };

    public static GlowSet of(int id) {
        return id >= 0 && id < SETS.length ? SETS[id] : SETS[GlowTheme.PRESET_MIKU];
    }

    public static GlowSet active() { return of(GlowTheme.preset); }
    public String bank() { return id == 0 ? "glow/" : "glow/set" + id + "/"; }
    public String art(String kind) { return "themes/" + kind + "_" + id + ".webp"; }

    public static int inset(int width, int height) {
        return width > height ? Math.round(Math.min(.45f * width, .47f * height)) : 0;
    }
}
