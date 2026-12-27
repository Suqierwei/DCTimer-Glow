package com.dctimer.glow;

/** Theme metadata. IDs 0–6 are the original Glow sets and stay stable; ids 7–46 are the crossover collection. */
public final class GlowSet {
    public final int id, paper, ink, accent, highlight, timerFace, timerSp, moveFace, moveSp, skin;
    public final float timerTracking, moveTracking;

    private GlowSet(int n, int paper, int ink, int accent, int highlight, int font, int size, int moves, int moveSize, int skin, float timerTracking, float moveTracking) {
        id = n; this.paper = paper; this.ink = ink; this.accent = accent; this.highlight = highlight;
        timerFace = font; timerSp = size; moveFace = moves; moveSp = moveSize; this.skin = skin;
        this.timerTracking = timerTracking; this.moveTracking = moveTracking;
    }

    private static final GlowSet[] SETS = {
        new GlowSet(0, 0xfff7f8fa, 0xff222933, 0xff465e80, 0xff6f9bd1, 3, 60, 2, 18, 0, 0f, 0f),
        new GlowSet(1, 0xffffedd3, 0xff442619, 0xff804009, 0xffc7832a, 1, 74, 1, 20, 0, 0f, 0f),
        new GlowSet(2, 0xffe1e6f6, 0xff1f284a, 0xff324477, 0xff6b7fc4, 0, 68, 0, 18, 0, 0f, 0f),
        new GlowSet(3, 0xffffe5df, 0xff53202a, 0xff8d2534, 0xffd85b6c, 7, 70, 2, 21, 0, 0f, 0f),
        new GlowSet(4, 0xffe2f8f6, 0xff053c45, 0xff00645e, 0xff42d4c2, 6, 80, 6, 21, 0, 0f, 0f),
        new GlowSet(5, 0xffc3eafa, 0xff071d3d, 0xff093965, 0xff3b9bda, 5, 82, 0, 19, 0, 0f, 0f),
        new GlowSet(6, 0xffffe5ee, 0xff48132e, 0xff8a244b, 0xffe0709c, 1, 72, 1, 19, 0, 0f, 0f),
        new GlowSet(7, 0xfffff1de, 0xff321711, 0xffb43a1f, 0xffe2a23a, 1, 72, 1, 20, 1, 0.012f, 0.02f),
        new GlowSet(8, 0xffe8eff8, 0xff0e1c2e, 0xff315d89, 0xffe1783e, 2, 72, 0, 19, 2, 0.016f, 0.025f),
        new GlowSet(9, 0xfffdebf0, 0xff2a101b, 0xffb21e46, 0xfff2a93b, 7, 76, 2, 20, 9, 0.01f, 0.025f),
        new GlowSet(10, 0xfffff1f2, 0xff401826, 0xffb42c49, 0xfff09ab1, 1, 70, 1, 20, 4, 0.014f, 0.03f),
        new GlowSet(11, 0xfffff2e6, 0xff2b1725, 0xffb52732, 0xffdca43b, 1, 72, 1, 20, 3, 0.018f, 0.025f),
        new GlowSet(12, 0xfffff8de, 0xff2b2238, 0xff9b5b10, 0xff4d65d8, 2, 74, 0, 19, 5, 0.022f, 0.03f),
        new GlowSet(13, 0xffe7faff, 0xff0b2b45, 0xff157db5, 0xff6ccdf0, 6, 76, 2, 19, 10, 0.012f, 0.025f),
        new GlowSet(14, 0xfff0f4fa, 0xff17243a, 0xff3f5f92, 0xffc9344b, 5, 70, 0, 18, 7, 0.04f, 0.035f),
        new GlowSet(15, 0xfffff2f6, 0xff3c243a, 0xff9a4b78, 0xffe4abc8, 1, 68, 2, 21, 4, 0.03f, 0.03f),
        new GlowSet(16, 0xfffbeaf5, 0xff34142d, 0xffb3223f, 0xffe8b538, 7, 76, 6, 20, 7, 0.012f, 0.02f),
        new GlowSet(17, 0xffeffbf1, 0xff163725, 0xff2b8d67, 0xffd9b24c, 6, 70, 2, 20, 4, 0.022f, 0.02f),
        new GlowSet(18, 0xfffff4de, 0xff2d1e14, 0xffa15e16, 0xffdda833, 1, 72, 1, 20, 3, 0.026f, 0.028f),
        new GlowSet(19, 0xfff4e8ff, 0xff2a1545, 0xff6f2da8, 0xffc894f0, 1, 74, 0, 20, 3, 0.026f, 0.028f),
        new GlowSet(20, 0xffeffbe7, 0xff17351c, 0xff3d8a3a, 0xfff0c85a, 7, 68, 2, 20, 4, 0.016f, 0.022f),
        new GlowSet(21, 0xffeaf7ff, 0xff102c4b, 0xff236bb2, 0xffd9b750, 1, 72, 1, 20, 6, 0.02f, 0.025f),
        new GlowSet(22, 0xffffefd9, 0xff30120d, 0xffc32b18, 0xfff4b225, 6, 78, 2, 20, 11, 0.008f, 0.022f),
        new GlowSet(23, 0xffeff9ff, 0xff182d4a, 0xff2a78cb, 0xffe65b8a, 6, 74, 2, 20, 8, 0.012f, 0.02f),
        new GlowSet(24, 0xfff8f2de, 0xff1b1b26, 0xff7c4a1a, 0xffd2aa55, 1, 70, 1, 20, 3, 0.026f, 0.03f),
        new GlowSet(25, 0xfff2fbea, 0xff203224, 0xff3c8a57, 0xfff4a85b, 1, 70, 2, 20, 4, 0.022f, 0.025f),
        new GlowSet(26, 0xffefeafa, 0xff21142e, 0xff6a2c91, 0xffc93d65, 1, 74, 0, 19, 2, 0.03f, 0.03f),
        new GlowSet(27, 0xfff0ebff, 0xff211a42, 0xff5a43b5, 0xffd5bd65, 5, 70, 0, 18, 9, 0.032f, 0.032f),
        new GlowSet(28, 0xffeaf4fa, 0xff102735, 0xff1e5d82, 0xffe35b74, 6, 76, 2, 20, 6, 0.015f, 0.022f),
        new GlowSet(29, 0xfff4eeea, 0xff1c1a24, 0xffc02a2f, 0xff2b7fbb, 2, 72, 0, 19, 9, 0.018f, 0.03f),
        new GlowSet(30, 0xfff2ecf8, 0xff1a142a, 0xff5e2c88, 0xffc73658, 1, 72, 1, 20, 2, 0.03f, 0.03f),
        new GlowSet(31, 0xfffff0d5, 0xff2a170d, 0xffb54316, 0xfff2b33b, 6, 77, 2, 20, 11, 0.009f, 0.024f),
        new GlowSet(32, 0xfff0f1ef, 0xff141a21, 0xff1c5b86, 0xffd7a83b, 2, 68, 0, 19, 5, 0.016f, 0.025f),
        new GlowSet(33, 0xffedf0f5, 0xff101b2a, 0xff174e7a, 0xffb82e32, 2, 72, 0, 19, 9, 0.015f, 0.028f),
        new GlowSet(34, 0xffeff3f7, 0xff152431, 0xff3a718c, 0xffb9d8e7, 2, 70, 0, 19, 6, 0.022f, 0.028f),
        new GlowSet(35, 0xffe9eff6, 0xff111a32, 0xff2a4878, 0xffb33745, 1, 70, 1, 20, 6, 0.03f, 0.03f),
        new GlowSet(36, 0xffedf8ff, 0xff17304c, 0xff2b84ca, 0xfff07ca5, 6, 74, 2, 20, 8, 0.014f, 0.022f),
        new GlowSet(37, 0xfff1f4f5, 0xff16252b, 0xff207a88, 0xffd4a23a, 2, 74, 0, 19, 11, 0.012f, 0.028f),
        new GlowSet(38, 0xfffff1f8, 0xff3b1b35, 0xffb34a7a, 0xffe8b855, 1, 70, 1, 20, 4, 0.022f, 0.026f),
        new GlowSet(39, 0xffeff8f6, 0xff102f32, 0xff227e82, 0xffd4ac4f, 1, 72, 1, 20, 3, 0.026f, 0.03f),
        new GlowSet(40, 0xfffff2e7, 0xff331311, 0xffb7371e, 0xfff2b340, 1, 74, 1, 20, 3, 0.022f, 0.028f),
        new GlowSet(41, 0xffebf5fa, 0xff12293a, 0xff2b7293, 0xffb1dedc, 1, 68, 2, 20, 6, 0.03f, 0.026f),
        new GlowSet(42, 0xffffeff3, 0xff341423, 0xffb52848, 0xffdd9e55, 1, 72, 1, 20, 4, 0.024f, 0.028f),
        new GlowSet(43, 0xfffff8d9, 0xff2b2010, 0xffd98610, 0xffd6342a, 6, 78, 2, 20, 10, 0.005f, 0.02f),
        new GlowSet(44, 0xfffff3e6, 0xff36241a, 0xffa96638, 0xfff0c06a, 6, 68, 2, 21, 4, 0.012f, 0.024f),
        new GlowSet(45, 0xffe8edf8, 0xff121d3b, 0xff2c4da3, 0xffe4b542, 2, 74, 0, 19, 5, 0.018f, 0.03f),
        new GlowSet(46, 0xfffff0fa, 0xff38224a, 0xffb060c5, 0xff6ecfe8, 6, 70, 2, 20, 6, 0.016f, 0.026f),
    };

    public static GlowSet of(int id) {
        return id >= 0 && id < SETS.length ? SETS[id] : SETS[GlowTheme.PRESET_MIKU];
    }

    public static GlowSet active() { return of(GlowTheme.preset); }
    public String bank() { return id == 0 ? "glow/" : "glow/set" + id + "/"; }
    public String art(String kind) { return "themes/" + kind + "_" + id + ".webp"; }

    /** 0 Glow originals, 1 龙族, 2 东方, 3 原神, 4 崩铁, 5 绝区零, 6 明日方舟, 7 蔚蓝档案, 8 鸣潮, 9 宝可梦. */
    public int family() {
        if (id <= 6) return 0; if (id <= 10) return 1; if (id <= 16) return 2; if (id <= 22) return 3;
        if (id <= 27) return 4; if (id <= 31) return 5; if (id <= 35) return 6; if (id <= 38) return 7;
        if (id <= 42) return 8; return 9;
    }

    public static int inset(int width, int height) {
        return width > height ? Math.round(Math.min(.45f * width, .47f * height)) : 0;
    }
}
