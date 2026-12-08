package dev.example.targetesp.effects;

import dev.example.targetesp.anim.*;
import dev.example.targetesp.gfx.*;
import dev.example.targetesp.target.*;
import org.joml.Vector3f;

/** 2. Gravity Lens — дуга, наклонённая к вектору движения; профиль аккреционного диска; волна сжатия при ударе. */
public final class GravityLensEffect extends ShaderEffect {
    private static final int N = 72;
    private static final Palette PAL = Palette.hex(0xFF7A2E, 0xFFD9A0, 0x9BE7FF);
    private final Spring lean = new Spring(55f, 0.5f);
    private final Vector3f dir = new Vector3f(0, 1, 0), tdir = new Vector3f(), e1 = new Vector3f(), e2 = new Vector3f(), W = new Vector3f();
    private final float[] px = new float[N + 1], py = new float[N + 1], pz = new float[N + 1];
    private final float[] thick = new float[N + 1], bright = new float[N + 1], wave = new float[N + 1];

    public GravityLensEffect() { super("lens", ADDITIVE, (N + 1) * 2, N * 6, s -> Idx.strip(s, N)); }
    @Override public Palette palette() { return PAL; }

    @Override protected void update(TargetFrame f) {
        float sp = f.vel.length();
        if (sp > 0.35f) tdir.set(f.vel).div(sp); else tdir.set(0, 1, 0);
        dir.lerp(tdir, 1f - (float) Math.exp(-f.dt * 5f));
        if (dir.lengthSquared() < 1e-4f) dir.set(tdir);
        dir.normalize();
        lean.target = Math.min(sp * 0.12f, 1.0f);
        lean.step(f.dt);
    }

    @Override protected int build(TargetFrame f, MeshWriter w) {
        e1.set(dir);
        e1.cross(f.toCam, e2);                                   // e2 ⟂ e1 и ⟂ взгляду → дуга лежит лицом к камере
        if (e2.lengthSquared() < 1e-6f) e2.set(f.right); else e2.normalize();

        float Ra = f.radius * 1.5f + 0.45f;
        float phiM = 1.2f + 0.25f * Math.min(1f, lean.value);
        float ls = lean.value;
        float wp = f.sinceHit * 1.7f, amp = (float) Math.exp(-f.sinceHit * 2.4f) * (1f + 0.3f * Math.max(0f, f.hit));
        float baseW = 0.14f * (0.8f + Ra * 0.25f) * (1f + 0.25f * Math.max(0f, f.hit));

        for (int k = 0; k <= N; k++) {
            float t = k / (float) N, phi = (t * 2f - 1f) * phiM;
            float cp = (float) Math.cos(phi), sp = (float) Math.sin(phi);
            float along = Ra * (0.85f * cp - 0.25f) + ls * cp * cp;      // выгиб в сторону движения
            float across = Ra * 1.1f * sp;
            float d = t - wp;
            float wv = (float) Math.exp(-d * d / 0.0081f) * amp;          // бегущая волна сжатия
            along -= wv * 0.22f * Ra;
            px[k] = f.center.x + e1.x * along + e2.x * across;
            py[k] = f.center.y + e1.y * along + e2.y * across;
            pz[k] = f.center.z + e1.z * along + e2.z * across;
            float th = (float) Math.pow(Math.sin(Math.PI * t), 0.7) * (0.55f + 0.9f * (1f - t));
            thick[k] = baseW * th * (1f - 0.45f * Math.min(1f, wv));
            bright[k] = 0.25f + 0.75f * (1f - t);
            wave[k] = Math.min(1f, wv);
        }
        for (int k = 0; k <= N; k++) {
            int a = Math.max(0, k - 1), b = Math.min(N, k + 1);
            // ширина ленты: cross(tangent, view) — view = вектор от камеры к точке = сама позиция (camera-relative)
            W.set(px[b] - px[a], py[b] - py[a], pz[b] - pz[a]).cross(px[k], py[k], pz[k]);
            if (W.lengthSquared() < 1e-10f) W.set(f.right); else W.normalize();
            float ix = f.center.x - px[k], iy = f.center.y - py[k], iz = f.center.z - pz[k];
            if (W.x * ix + W.y * iy + W.z * iz < 0f) W.negate();          // внутренний край — к цели
            float hw = thick[k] * 0.5f, t = k / (float) N;
            w.vertex(px[k] + W.x * hw, py[k] + W.y * hw, pz[k] + W.z * hw, t, 0f, t, 0f, bright[k], wave[k]);
            w.vertex(px[k] - W.x * hw, py[k] - W.y * hw, pz[k] - W.z * hw, t, 1f, t, 1f, bright[k], wave[k]);
        }
        return N * 6;
    }
}
