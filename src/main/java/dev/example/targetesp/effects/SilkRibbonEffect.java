package dev.example.targetesp.effects;

import dev.example.targetesp.anim.*;
import dev.example.targetesp.gfx.*;
import dev.example.targetesp.target.*;
import org.joml.Vector3f;

/** 4. Silk Ribbon — непрерывная camera-facing лента по фигуре Лиссажу, ширина переменная, затухание к хвосту. */
public final class SilkRibbonEffect extends ShaderEffect {
    private static final int N = 96;
    private static final Palette PAL = Palette.hex(0x7C5CFF, 0x41F0C0, 0xFFFFFF);
    private final Spring boost = new Spring(40f, 0.45f), amp = new Spring(70f, 0.35f);
    private final float[] px = new float[N + 1], py = new float[N + 1], pz = new float[N + 1];
    private final Vector3f W = new Vector3f();
    private float phase;

    public SilkRibbonEffect() { super("silk", ALPHA, (N + 1) * 2, N * 6, s -> Idx.strip(s, N)); amp.snap(1f); }
    @Override public Palette palette() { return PAL; }

    @Override protected void update(TargetFrame f) {
        if (f.hitPulse) { boost.velocity += 5f; amp.velocity += 4f; }
        boost.target = 0f; boost.step(f.dt);
        amp.target = 1f; amp.step(f.dt);
        phase += f.dt * (0.9f + Math.max(0f, boost.value));
    }

    @Override protected int build(TargetFrame f, MeshWriter w) {
        float a = Math.max(0.4f, amp.value);
        float rx = (f.radius * 1.05f + 0.40f) * a, ry = f.height * 0.55f * a;
        float prec = f.time * 0.3f, cp = (float) Math.cos(prec), sp = (float) Math.sin(prec);
        for (int k = 0; k <= N; k++) {
            float s = phase - k * 0.065f;                                // k=0 — голова, дальше хвост
            float x = (float) Math.sin(3f * s + 0.6f), y = (float) Math.sin(4f * s), z = (float) Math.sin(5f * s + 1.1f);
            px[k] = f.center.x + (x * cp - z * sp) * rx;                 // Лиссажу (3:4:5) + медленная прецессия вокруг Y
            py[k] = f.center.y + y * ry;
            pz[k] = f.center.z + (x * sp + z * cp) * rx;
        }
        float baseW = 0.09f + 0.04f * Math.min(1.5f, Math.max(0f, f.hit));
        for (int k = 0; k <= N; k++) {
            int p = Math.max(0, k - 1), n = Math.min(N, k + 1);
            // cross(касательная, вектор от камеры к точке) — ширина строго перпендикулярна взгляду
            W.set(px[n] - px[p], py[n] - py[p], pz[n] - pz[p]).cross(px[k], py[k], pz[k]);
            if (W.lengthSquared() < 1e-10f) W.set(f.right); else W.normalize();
            float u = k / (float) N;
            float hw = 0.5f * baseW * Mathx.smoothstep(0f, 0.05f, u) * (float) Math.pow(1f - u, 1.1f)
                    * (0.8f + 0.2f * (float) Math.sin(u * 18f - phase * 2f));
            w.vertex(px[k] + W.x * hw, py[k] + W.y * hw, pz[k] + W.z * hw, u, -1f, u, 0f, 0f, 0f);
            w.vertex(px[k] - W.x * hw, py[k] - W.y * hw, pz[k] - W.z * hw, u,  1f, u, 1f, 0f, 0f);
        }
        return N * 6;
    }
}
