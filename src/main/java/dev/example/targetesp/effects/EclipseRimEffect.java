package dev.example.targetesp.effects;

import dev.example.targetesp.anim.*;
import dev.example.targetesp.gfx.*;
import dev.example.targetesp.target.*;
import org.joml.Vector3f;

/** 5. Eclipse Rim — billboard за целью; «луна» в центре, направленный полумесяц; поворот к камере, вспышка по краю. */
public final class EclipseRimEffect extends ShaderEffect {
    private static final Palette PAL = Palette.hex(0xFF9A3C, 0xFFE9B8, 0x7FD6FF);
    private final Spring angle = new Spring(28f, 0.7f), shift = new Spring(60f, 0.8f), kick = new Spring(130f, 0.3f);
    private final Vector3f L = new Vector3f();

    public EclipseRimEffect() { super("eclipse", PREMULT, 4, 6, Idx::quad); }
    @Override public Palette palette() { return PAL; }

    @Override protected void update(TargetFrame f) {
        float a = f.time * 0.22f;
        L.set((float) Math.cos(a), 0.35f, (float) Math.sin(a));
        L.fma(0.55f, f.toCam).normalize();                               // ось света тянется к камере
        float lx = L.dot(f.right), ly = L.dot(f.up);
        float inPlane = Math.min(1f, (float) Math.hypot(lx, ly));       // ось ⟂ взгляду → тонкий полумесяц; ∥ → кольцо
        float raw = (float) Math.atan2(ly, lx);
        angle.target = angle.value + Mathx.wrapPi(raw - angle.value);    // кратчайший поворот
        angle.step(f.dt);
        shift.target = 0.10f + 0.32f * inPlane; shift.step(f.dt);
        if (f.hitPulse) kick.velocity += 10f;
        kick.target = 0f; kick.step(f.dt);
    }

    @Override protected void params(TargetFrame f, float[] p1, float[] p2) {
        p1[0] = (float) Math.cos(angle.value); p1[1] = (float) Math.sin(angle.value); p1[2] = shift.value;
        p2[0] = Mathx.clamp01(f.flash * 0.8f + Math.max(0f, f.hit) * 0.6f);   // вспышка по краю
        p2[1] = 0.015f * kick.value;
    }

    @Override protected int build(TargetFrame f, MeshWriter w) {
        float off = f.radius + 0.45f;                                     // за целью, вдоль луча взгляда
        float S = (Math.max(f.height, f.radius * 2f) * 0.5f + 0.25f) * 1.55f;
        S *= (f.camDist + off) / Math.max(f.camDist, 0.5f);               // компенсация перспективы → угловой размер стабилен
        float cx = f.center.x + f.forward.x * off, cy = f.center.y + f.forward.y * off, cz = f.center.z + f.forward.z * off;
        float rx = f.right.x * S, ry = f.right.y * S, rz = f.right.z * S;
        float ux = f.up.x * S,    uy = f.up.y * S,    uz = f.up.z * S;
        w.vertex(cx - rx - ux, cy - ry - uy, cz - rz - uz, -1f, -1f, 0, 0, 0, 0);
        w.vertex(cx + rx - ux, cy + ry - uy, cz + rz - uz,  1f, -1f, 0, 0, 0, 0);
        w.vertex(cx + rx + ux, cy + ry + uy, cz + rz + uz,  1f,  1f, 0, 0, 0, 0);
        w.vertex(cx - rx + ux, cy - ry + uy, cz - rz + uz, -1f,  1f, 0, 0, 0, 0);
        return 6;
    }
}
