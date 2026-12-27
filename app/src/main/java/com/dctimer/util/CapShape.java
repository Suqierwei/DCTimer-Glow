package com.dctimer.util;

public final class CapShape {
    private CapShape() {}

    // Clockwise from top left in local face coordinates, before projection.
    public static float radius(int n, int row, int col, int corner) {
        int x = col * 2 + 1 - n, y = row * 2 + 1 - n;
        boolean inX = x == 0 || (x < 0) == (corner == 1 || corner == 2);
        boolean inY = y == 0 || (y < 0) == (corner >= 2);
        if (x == 0 && y == 0) return 0.44f;
        if (inX && inY) return x == 0 || y == 0 ? 0.36f : 0.105f;
        return 0.065f;
    }
}
