package dev.example.targetesp.anim;

public final class Mathx {
    public static final float TAU = (float) (Math.PI * 2.0);
    private Mathx() {}
    public static float clamp01(float v) { return v < 0f ? 0f : Math.min(v, 1f); }
    public static float wrapPi(float a) {
        while (a > Math.PI) a -= TAU;
        while (a < -Math.PI) a += TAU;
        return a;
    }
    public static float smoothstep(float a, float b, float x) {
        float t = clamp01((x - a) / (b - a));
        return t * t * (3f - 2f * t);
    }
}
