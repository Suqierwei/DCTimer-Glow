package com.dctimer.util;

/**
 * Maps the fixed WCA color orientation used by the scramblers and solvers
 * (U white, F green, D yellow, B blue, L orange, R red) to the user's
 * configured default hold orientation (bottom color + front color).
 *
 * Color/face indices follow the solver checkbox order used by DCTimer:
 * 0=D(yellow), 1=U(white), 2=L(orange), 3=R(red), 4=F(green), 5=B(blue).
 * The canonical face index doubles as the color index.
 */
public final class CubeOrientation {
    public static final int YELLOW = 0;
    public static final int WHITE = 1;
    public static final int ORANGE = 2;
    public static final int RED = 3;
    public static final int GREEN = 4;
    public static final int BLUE = 5;

    private static final char[] FACE_CHARS = {'D', 'U', 'L', 'R', 'F', 'B'};
    private static final int[][] NORMALS = {
            {0, -1, 0}, {0, 1, 0}, {-1, 0, 0}, {1, 0, 0}, {0, 0, 1}, {0, 0, -1}
    };
    private static final int[][] AXIS_PERMS = {
            {0, 1, 2}, {0, 2, 1}, {1, 0, 2}, {1, 2, 0}, {2, 0, 1}, {2, 1, 0}
    };
    // Face-position permutations of the three whole-cube rotations.
    private static final int[] X_MAP = {4, 5, 2, 3, 1, 0};
    private static final int[] Y_MAP = {0, 1, 5, 4, 2, 3};
    private static final int[] Z_MAP = {2, 3, 1, 0, 4, 5};

    // 2D NxN image color-index order used by Cube.image / ColorSchemeView: D,B,R,U,F,L.
    private static final int[] OUR_TO_NXN = {0, 3, 5, 2, 4, 1};
    private static final int[] NXN_TO_OUR = {0, 5, 3, 1, 4, 2};

    private static final CubeOrientation[] LOOKUP = new CubeOrientation[36];
    public static final CubeOrientation DEFAULT;

    static {
        for (int bottom = 0; bottom < 6; bottom++) {
            for (int front = 0; front < 6; front++) {
                if (front == bottom || front == (bottom ^ 1)) continue;
                LOOKUP[bottom * 6 + front] = new CubeOrientation(bottom, front);
            }
        }
        DEFAULT = LOOKUP[YELLOW * 6 + GREEN];
    }

    private final int bottomColor;
    private final int frontColor;
    /** canonical face/color index -> face position in the selected orientation */
    private final int[] faceMap;
    /** face position -> canonical face/color index */
    private final int[] colorAtPosition;

    public static CubeOrientation of(int bottomColor, int frontColor) {
        if (bottomColor < 0 || bottomColor > 5 || frontColor < 0 || frontColor > 5
                || frontColor == bottomColor || frontColor == (bottomColor ^ 1)) {
            return DEFAULT;
        }
        CubeOrientation result = LOOKUP[bottomColor * 6 + frontColor];
        return result == null ? DEFAULT : result;
    }

    public int getBottomColor() {
        return bottomColor;
    }

    public int getFrontColor() {
        return frontColor;
    }

    public int mapFace(int canonicalFace) {
        return faceMap[canonicalFace];
    }

    public int colorAtPosition(int position) {
        return colorAtPosition[position];
    }

    /** Converts a solver color mask (bit order D,U,L,R,F,B) to a current-face mask. */
    public int colorMaskToFaceMask(int colorMask) {
        int mask = 0;
        for (int color = 0; color < 6; color++) {
            if (((colorMask >> color) & 1) != 0) mask |= 1 << faceMap[color];
        }
        return mask;
    }

    /** Converts a current-face mask back to a solver color mask. */
    public int faceMaskToColorMask(int faceMask) {
        int mask = 0;
        for (int position = 0; position < 6; position++) {
            if (((faceMask >> position) & 1) != 0) mask |= 1 << colorAtPosition[position];
        }
        return mask;
    }

    /**
     * Keeps a facelet state produced by applying the oriented scramble string, then
     * recolors it so the displayed cube centers match the chosen holding orientation.
     */
    public String transformFaceletColors(String state) {
        if (state == null) return null;
        StringBuilder result = new StringBuilder(state.length());
        for (int i = 0; i < state.length(); i++) {
            int color = faceIndex(state.charAt(i));
            if (color >= 0) {
                result.append(FACE_CHARS[colorAtPosition[color]]);
            } else {
                result.append(state.charAt(i));
            }
        }
        return result.toString();
    }

    /**
     * Remaps the 2D NxN image palette (order D,B,R,U,F,L) to the selected orientation.
     * The scramble passed to the image renderer is already rotated, so only color labels change.
     */
    public int[] mapNxNColors(int[] colorsInNxnOrder) {
        int[] result = colorsInNxnOrder.clone();
        for (int i = 0; i < 6; i++) {
            int ourColor = NXN_TO_OUR[i];
            int mappedOurColor = colorAtPosition[ourColor];
            result[i] = colorsInNxnOrder[OUR_TO_NXN[mappedOurColor]];
        }
        return result;
    }

    /**
     * Rewrites a scramble written for the canonical orientation so it can be
     * applied while holding the cube with the configured bottom/front colors.
     * Handles face turns, wide turns, and whole-cube x/y/z rotations.
     */
    public String transformScramble(String scramble) {
        if (scramble == null || scramble.length() == 0) return scramble;
        StringBuilder result = new StringBuilder(scramble.length());
        int i = 0;
        while (i < scramble.length()) {
            int j = i;
            while (j < scramble.length() && !Character.isWhitespace(scramble.charAt(j))) j++;
            if (j > i) result.append(transformToken(scramble.substring(i, j)));
            if (j < scramble.length()) {
                result.append(scramble.charAt(j));
                i = j + 1;
            } else {
                i = j;
            }
        }
        return result.toString();
    }

    private String transformToken(String token) {
        int i = 0;
        while (i < token.length() && Character.isDigit(token.charAt(i))) i++;
        if (i < token.length()) {
            int face = faceIndex(token.charAt(i));
            if (face >= 0 && isMoveSuffix(token.substring(i + 1))) {
                char mapped = FACE_CHARS[faceMap[face]];
                if (Character.isLowerCase(token.charAt(i))) mapped = Character.toLowerCase(mapped);
                return token.substring(0, i) + mapped + token.substring(i + 1);
            }
        }
        String rotation = transformRotationToken(token);
        return rotation == null ? token : rotation;
    }

    private static boolean isMoveSuffix(String suffix) {
        // Accept standard suffixes: "", "'", "2", "w", "w'", "w2".
        if (suffix.length() > 3) return false;
        boolean wide = false, prime = false, half = false;
        for (int i = 0; i < suffix.length(); i++) {
            char c = suffix.charAt(i);
            if (c == 'w') {
                if (wide || i != 0) return false;
                wide = true;
            } else if (c == '\'') {
                if (prime) return false;
                prime = true;
            } else if (c == '2') {
                if (half) return false;
                half = true;
            } else {
                return false;
            }
        }
        return true;
    }

    private static int faceIndex(char c) {
        char upper = Character.toUpperCase(c);
        for (int i = 0; i < FACE_CHARS.length; i++) {
            if (FACE_CHARS[i] == upper) return i;
        }
        return -1;
    }

    private String transformRotationToken(String token) {
        if (token == null || token.length() == 0 || token.length() > 2) return null;
        char axis = token.charAt(0);
        int[] base;
        if (axis == 'x') base = X_MAP;
        else if (axis == 'y') base = Y_MAP;
        else if (axis == 'z') base = Z_MAP;
        else return null;
        int power;
        if (token.length() == 1) power = 1;
        else if (token.charAt(1) == '\'') power = 3;
        else if (token.charAt(1) == '2') power = 2;
        else return null;
        int[] rotation = powerMap(base, power);
        int[] conjugated = new int[6];
        for (int position = 0; position < 6; position++) {
            conjugated[position] = faceMap[rotation[colorAtPosition[position]]];
        }
        String name = rotationName(conjugated);
        return name == null ? token : name;
    }

    private static String rotationName(int[] map) {
        int[][] bases = {X_MAP, Y_MAP, Z_MAP};
        char[] names = {'x', 'y', 'z'};
        String[] suffixes = {"", "'", "2"};
        int[] powers = {1, 3, 2};
        for (int base = 0; base < bases.length; base++) {
            for (int k = 0; k < powers.length; k++) {
                if (same(powerMap(bases[base], powers[k]), map)) return names[base] + suffixes[k];
            }
        }
        return null;
    }

    private static int[] powerMap(int[] map, int power) {
        int[] result = {0, 1, 2, 3, 4, 5};
        for (int i = 0; i < power; i++) {
            int[] next = new int[6];
            for (int face = 0; face < 6; face++) next[face] = map[result[face]];
            result = next;
        }
        return result;
    }

    private static boolean same(int[] a, int[] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) return false;
        }
        return true;
    }

    private CubeOrientation(int bottomColor, int frontColor) {
        this.bottomColor = bottomColor;
        this.frontColor = frontColor;
        int[][] rotation = findRotation(bottomColor, frontColor);
        if (rotation == null) {
            faceMap = new int[]{0, 1, 2, 3, 4, 5};
        } else {
            int[] map = new int[6];
            for (int face = 0; face < 6; face++) {
                map[face] = faceIndexOf(apply(rotation, NORMALS[face]));
            }
            faceMap = map;
        }
        colorAtPosition = new int[6];
        for (int color = 0; color < 6; color++) {
            colorAtPosition[faceMap[color]] = color;
        }
    }

    private static int[][] findRotation(int bottomColor, int frontColor) {
        int[] targetBottom = NORMALS[0];
        int[] targetFront = NORMALS[4];
        for (int[] perm : AXIS_PERMS) {
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sy = -1; sy <= 1; sy += 2) {
                    for (int sz = -1; sz <= 1; sz += 2) {
                        int[] signs = {sx, sy, sz};
                        int[][] matrix = new int[3][3];
                        for (int axis = 0; axis < 3; axis++) {
                            matrix[perm[axis]][axis] = signs[axis];
                        }
                        if (determinant(matrix) != 1) continue;
                        if (same(apply(matrix, NORMALS[bottomColor]), targetBottom)
                                && same(apply(matrix, NORMALS[frontColor]), targetFront)) {
                            return matrix;
                        }
                    }
                }
            }
        }
        return null;
    }

    private static int[] apply(int[][] matrix, int[] vector) {
        int[] result = new int[3];
        for (int row = 0; row < 3; row++) {
            result[row] = matrix[row][0] * vector[0] + matrix[row][1] * vector[1]
                    + matrix[row][2] * vector[2];
        }
        return result;
    }

    private static int faceIndexOf(int[] normal) {
        for (int i = 0; i < NORMALS.length; i++) {
            if (same(NORMALS[i], normal)) return i;
        }
        return -1;
    }

    private static int determinant(int[][] matrix) {
        return matrix[0][0] * (matrix[1][1] * matrix[2][2] - matrix[1][2] * matrix[2][1])
                - matrix[0][1] * (matrix[1][0] * matrix[2][2] - matrix[1][2] * matrix[2][0])
                + matrix[0][2] * (matrix[1][0] * matrix[2][1] - matrix[1][1] * matrix[2][0]);
    }
}
