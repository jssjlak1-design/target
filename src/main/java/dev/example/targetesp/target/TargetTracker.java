package dev.example.targetesp.target;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

/** Захват цели: прицел ИЛИ недавний удар; удержание по таймауту. */
public final class TargetTracker {
    private static final int AIM_HOLD = 30, HIT_HOLD = 60; // тики
    private int entityId = -1;
    private long holdUntil;

    public void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) { entityId = -1; return; }
        long now = mc.world.getTime();
        if (mc.crosshairTarget instanceof EntityHitResult ehr
                && ehr.getEntity() instanceof LivingEntity le && le != mc.player && le.isAlive()) {
            select(le, now + AIM_HOLD);
        }
        if (entityId != -1) {
            Entity e = mc.world.getEntityById(entityId);
            if (!(e instanceof LivingEntity le) || !le.isAlive() || now > holdUntil) entityId = -1;
        }
    }

    public void onAttack(Entity e, long now) {
        if (e instanceof LivingEntity le && le.isAlive()) select(le, now + HIT_HOLD);
    }

    private void select(LivingEntity e, long until) {
        holdUntil = (e.getId() == entityId) ? Math.max(holdUntil, until) : until;
        entityId = e.getId();
    }

    public LivingEntity resolve(MinecraftClient mc) {
        if (entityId == -1 || mc.world == null) return null;
        return mc.world.getEntityById(entityId) instanceof LivingEntity le && le.isAlive() ? le : null;
    }
}
