package com.dctimer.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CubeOrientationTest {
    @Test
    public void defaultOrientationIsIdentity() {
        CubeOrientation o = CubeOrientation.DEFAULT;
        assertEquals(CubeOrientation.YELLOW, o.getBottomColor());
        assertEquals(CubeOrientation.GREEN, o.getFrontColor());
        assertEquals("R U R' F2 Bw 3Uw' x y' z2",
                o.transformScramble("R U R' F2 Bw 3Uw' x y' z2"));
        assertEquals(2, o.colorMaskToFaceMask(1 << 1));
    }

    @Test
    public void whiteBottomBlueFrontRotatesWhiteToD() {
        CubeOrientation o = CubeOrientation.of(CubeOrientation.WHITE, CubeOrientation.BLUE);
        assertEquals(0, o.mapFace(CubeOrientation.WHITE));
        assertEquals(4, o.mapFace(CubeOrientation.BLUE));
        assertEquals("R D R' D' R' B R2 D' R' D' R D R' B'",
                o.transformScramble("R U R' U' R' F R2 U' R' U' R U R' F'"));
        assertEquals(1 << 0, o.colorMaskToFaceMask(1 << 1));
        assertEquals(CubeOrientation.WHITE, o.colorAtPosition(0));
        assertEquals(CubeOrientation.BLUE, o.colorAtPosition(4));
    }

    @Test
    public void displayStateAndImagePaletteFollowTheOrientation() {
        CubeOrientation o = CubeOrientation.of(CubeOrientation.WHITE, CubeOrientation.BLUE);
        String solved = "UUUUUUUUURRRRRRRRRFFFFFFFFFDDDDDDDDDLLLLLLLLLBBBBBBBBB";
        assertEquals("DDDDDDDDDRRRRRRRRRBBBBBBBBBUUUUUUUUULLLLLLLLLFFFFFFFFF",
                o.transformFaceletColors(solved));
        int[] nxn = {0xffffff00, 0xff0000ff, 0xffff0000, 0xffffffff, 0xff009900, 0xffff9900};
        int[] mapped = o.mapNxNColors(nxn);
        assertEquals(0xffffffff, mapped[0]);
        assertEquals(0xff009900, mapped[1]);
        assertEquals(0xffff0000, mapped[2]);
        assertEquals(0xffffff00, mapped[3]);
        assertEquals(0xff0000ff, mapped[4]);
        assertEquals(0xffff9900, mapped[5]);
    }

    @Test
    public void allTwentyFourOrientationsMapCorrectly() {
        int count = 0;
        for (int bottom = 0; bottom < 6; bottom++) {
            for (int front = 0; front < 6; front++) {
                if (front == bottom || front == (bottom ^ 1)) continue;
                count++;
                CubeOrientation o = CubeOrientation.of(bottom, front);
                assertEquals(bottom, o.getBottomColor());
                assertEquals(front, o.getFrontColor());
                assertEquals(0, o.mapFace(bottom));
                assertEquals(4, o.mapFace(front));
                for (int mask = 0; mask < 64; mask++) {
                    assertEquals(mask, o.faceMaskToColorMask(o.colorMaskToFaceMask(mask)));
                }
            }
        }
        assertEquals(24, count);
    }
}
