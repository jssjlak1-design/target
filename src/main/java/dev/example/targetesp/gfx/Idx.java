package dev.example.targetesp.gfx;

import java.nio.ShortBuffer;

/** Статические генераторы индексов (заполняются один раз при создании меша). */
public final class Idx {
    private Idx() {}
    private static void tri(ShortBuffer s, int a, int b, int c) { s.put((short) a).put((short) b).put((short) c); }

    public static void grid(ShortBuffer s, int nu, int nv) {
        int st = nu + 1;
        for (int j = 0; j < nv; j++) for (int i = 0; i < nu; i++) {
            int a = j * st + i, b = a + 1, c = a + st, d = c + 1;
            tri(s, a, b, c); tri(s, b, d, c);
        }
    }
    /** Лента: вершины идут парами (2k, 2k+1). */
    public static void strip(ShortBuffer s, int segs) {
        for (int k = 0; k < segs; k++) {
            int a = 2 * k, b = a + 1, c = a + 2, d = a + 3;
            tri(s, a, b, c); tri(s, b, d, c);
        }
    }
    public static void sequential(ShortBuffer s, int n) { for (int i = 0; i < n; i++) s.put((short) i); }
    public static void quad(ShortBuffer s) { tri(s, 0, 1, 2); tri(s, 0, 2, 3); }
}
