package dev.example.targetesp.target;

import dev.example.targetesp.anim.*;
import dev.example.targetesp.bridge.FrameInput;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Менеджер переходов: fade-in/out, перелёт якоря при смене цели (пружина на смещении
 * от новой цели, поэтому float-точность не страдает), пружина удара, сглаженная скорость.
 */
public final class TargetTransitionManager {
    private static final float HIT_IMPULSE = 26f;

    private int entityId = -1;
    private boolean hasBase, hasPrev, pendingHit;
    private double bx, by, bz, px, py, pz;
    private float prevHurt, curHurt, sinceHit = 9f;

    private final Spring3 offset = new Spring3(46f, 0.55f);   // недодемпфированный → перелёт
    private final Spring fade = new Spring(70f, 1.0f);
    private final Spring hit = new Spring(150f, 0.28f);
    private final Spring radiusS = new Spring(60f, 1.0f), heightS = new Spring(60f, 1.0f);
    private final org.joml.Vector3f vel = new org.joml.Vector3f();
    private final TargetFrame frame = new TargetFrame();

    /** Раз в клиентский тик. e == null → цель потеряна, идёт fade-out. */
    public void tick(LivingEntity e) {
        if (e == null) { fade.target = 0f; return; }
        if (e.getId() != entityId) switchTo(e);
        prevHurt = curHurt;
        curHurt = e.hurtTime;
        if (curHurt > prevHurt) { pendingHit = true; hit.velocity += HIT_IMPULSE; sinceHit = 0f; }
        fade.target = 1f;
    }

    private void switchTo(LivingEntity e) {
        double nx = e.getX(), ny = e.getY() + e.getHeight() * 0.5, nz = e.getZ();
        boolean had = entityId != -1 && hasBase && fade.value > 0.03f;
        if (had) { // старый якорь → смещение от новой цели; скорость пружин сохраняется
            offset.x.value = (float) (bx + offset.x.value - nx);
            offset.y.value = (float) (by + offset.y.value - ny);
            offset.z.value = (float) (bz + offset.z.value - nz);
            fade.value *= 0.35f;
            radiusS.target = e.getWidth() * 0.5f; heightS.target = e.getHeight();
        } else {
            offset.snapZero(); fade.value = 0f; vel.zero(); hasPrev = false;
            radiusS.snap(e.getWidth() * 0.5f); heightS.snap(e.getHeight());
        }
        bx = nx; by = ny; bz = nz; hasBase = true;
        entityId = e.getId();
        hit.snap(0f); sinceHit = 9f;
        curHurt = prevHurt = e.hurtTime; pendingHit = false;
    }

    /** Раз в кадр. Возвращает null, если рисовать нечего. */
    public TargetFrame update(FrameInput in, Palette pal) {
        if (entityId == -1 && fade.value < 0.004f) return null;
        float dt = in.dt;
        LivingEntity e = (in.mc.world.getEntityById(entityId) instanceof LivingEntity le && le.isAlive()) ? le : null;
        if (e != null) {
            Vec3d p = e.getLerpedPos(in.tickProgress);
            double nx = p.x, ny = p.y + e.getHeight() * 0.5, nz = p.z;
            if (hasPrev && dt > 1e-5f) {
                float k = 1f - (float) Math.exp(-dt * 10f);
                vel.x += ((float) ((nx - px) / dt) - vel.x) * k;
                vel.y += ((float) ((ny - py) / dt) - vel.y) * k;
                vel.z += ((float) ((nz - pz) / dt) - vel.z) * k;
            }
            px = bx = nx; py = by = ny; pz = bz = nz; hasPrev = true;
            radiusS.target = e.getWidth() * 0.5f; heightS.target = e.getHeight();
        } else {
            fade.target = 0f;
        }
        offset.x.target = offset.y.target = offset.z.target = 0f;
        offset.step(dt); fade.step(dt); hit.step(dt); radiusS.step(dt); heightS.step(dt);
        sinceHit = Math.min(sinceHit + dt, 9f);
        if (fade.target == 0f && fade.value < 0.004f) { entityId = -1; return null; }

        TargetFrame f = frame;
        f.center.set((float) (bx + offset.x.value - in.camX),
                     (float) (by + offset.y.value - in.camY),
                     (float) (bz + offset.z.value - in.camZ));
        f.camDist = f.center.length();
        if (f.camDist > 1e-4f) f.toCam.set(f.center).negate().div(f.camDist); else f.toCam.set(f.forward).negate();
        f.right.set(in.right); f.up.set(in.up); f.forward.set(in.forward);
        f.vel.set(vel);
        f.alpha = Mathx.clamp01(fade.value);
        f.hit = hit.value; f.hitVel = hit.velocity;
        f.flash = Mathx.clamp01((prevHurt + (curHurt - prevHurt) * in.tickProgress) / 10f);
        f.sinceHit = sinceHit; f.time = in.time; f.dt = dt;
        f.radius = Math.max(0.15f, radiusS.value); f.height = Math.max(0.3f, heightS.value);
        f.hitPulse = pendingHit; pendingHit = false;
        f.palette = pal;
        return f;
    }
}
