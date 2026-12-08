package dev.example.targetesp.target;

import org.joml.Vector3f;

/** Палитра из 3 цветов: основной, акцентный, вспышка при hurtTime > 0. */
public record Palette(Vector3f main, Vector3f accent, Vector3f flash) {
    public static Palette hex(int m, int a, int f) { return new Palette(rgb(m), rgb(a), rgb(f)); }
    private static Vector3f rgb(int c) {
        return new Vector3f(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f);
    }
}
