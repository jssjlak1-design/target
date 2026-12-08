package dev.example.targetesp.effects;

import dev.example.targetesp.anim.*;
import dev.example.targetesp.gfx.*;
import dev.example.targetesp.target.*;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.Random;

/** 3. Origami Shards — 10 плоских треугольников на разной глубине; дрейф, разлёт по пружине при уроне, сборка. */
public final class OrigamiShardsEffect extends ShaderEffect {
    private static final int N = 10;                                      // допустимо 8..12
    private static final Palette PAL = Palette.hex(0xF2E6D0, 0xE8553B, 0xFFE27A);
    private static final float[] LX = {0f, -0.866f, 0.866f}, LY = {1f, -0.5f, -0.5f};
    private static final Vector3f LIGHT = new Vector3f(0.4f, 0.8f, 0.3f).normalize();

    private final Vector3f[] dir = new Vector3f[N], axis = new Vector3f[N];
    private final float[] rad = new float[N], size = new float[N], phase = new float[N],
            spin = new float[N], kick = new float[N], depth = new float[N];
    private final Spring[] scatter = new Spring[N];
    private final Quaternionf q = new Quaternionf();
    private final Vector3f l = new Vector3f(), n = new Vector3f();

    public OrigamiShardsEffect() {
        super("shards", ALPHA, N * 3, N * 3, s -> Idx.sequential(s, N * 3));
        Random rnd = new Random(0x5EED);
        for (int i = 0; i < N; i++) {
            float y = 1f - 2f * (i + 0.5f) / N, r = (float) Math.sqrt(1f - y * y), th = i * 2.399963f; // сфера Фибоначчи
            dir[i] = new Vector3f((float) Math.cos(th) * r, y, (float) Math.sin(th) * r);
            axis[i] = new Vector3f(rnd.nextFloat() - 0.5f, rnd.nextFloat() - 0.5f, rnd.nextFloat() - 0.5f);
            if (axis[i].lengthSquared() < 1e-3f) axis[i].set(0, 1, 0);
            axis[i].normalize();
            rad[i] = 0.9f + 0.9f * ((i * 0.618f) % 1f);                  // «глубина»: радиус оболочки
            depth[i] = (rad[i] - 0.9f) / 0.9f;
            size[i] = 0.18f + 0.16f * rnd.nextFloat();
            phase[i] = rnd.nextFloat() * Mathx.TAU;
            spin[i] = (0.6f + 1.2f * rnd.nextFloat()) * (rnd.nextBoolean() ? 1f : -1f);
            kick[i] = 8f + 6f * rnd.nextFloat();
            scatter[i] = new Spring(55f + 25f * rnd.nextFloat(), 0.35f + 0.15f * rnd.nextFloat());
        }
    }
    @Override public Palette palette() { return PAL; }

    @Override protected void update(TargetFrame f) {
        for (int i = 0; i < N; i++) {
            if (f.hitPulse) scatter[i].velocity += kick[i];
            scatter[i].target = 0f;                                      // пружина собирает обратно
            scatter[i].step(f.dt);
        }
    }

    @Override protected int build(TargetFrame f, MeshWriter w) {
        float t = f.time;
        for (int i = 0; i < N; i++) {
            float sc = scatter[i].value, ph = phase[i];
            float rxz = (f.radius + 0.35f) * rad[i] * 1.15f, ry = f.height * 0.55f * rad[i] * 1.1f;
            float out = sc * (1.4f + 0.6f * depth[i]);
            float cx = f.center.x + dir[i].x * rxz + (float) Math.sin(t * 0.7f + ph) * 0.10f + dir[i].x * out;
            float cy = f.center.y + dir[i].y * ry  + (float) Math.cos(t * 0.5f + ph * 1.3f) * 0.12f + dir[i].y * out;
            float cz = f.center.z + dir[i].z * rxz + (float) Math.sin(t * 0.6f + ph * 0.7f) * 0.10f + dir[i].z * out;
            float ang = ph + t * spin[i] + sc * 3.2f * Math.signum(spin[i]);
            q.fromAxisAngleRad(axis[i], ang);
            float s = size[i] * (1f + 0.25f * Math.min(sc, 1.5f));
            n.set(0, 0, 1).rotate(q);
            float light = Math.abs(n.dot(LIGHT));
            for (int k = 0; k < 3; k++) {
                l.set(LX[k] * s, LY[k] * s, 0f).rotate(q);
                w.vertex(cx + l.x, cy + l.y, cz + l.z, light, depth[i],
                        k == 0 ? 1f : 0f, k == 1 ? 1f : 0f, k == 2 ? 1f : 0f, i / (float) N);
            }
        }
        return N * 3;
    }
}
