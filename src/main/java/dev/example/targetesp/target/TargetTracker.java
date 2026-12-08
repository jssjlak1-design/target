package dev.example.targetesp.target;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.hit.EntityHitResult;

/** Захват цели: прицел ИЛИ недавний удар; удержание по локальным тикам. */
public final class TargetTracker {
    private static final int AIM_HOLD = 40, HIT_HOLD = 80; // 2 с / 4 с
    private int entityId = -1;
    private int holdTicks;

    public void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) {
            entityId = -1;
            holdTicks = 0;
            return;
        }

        LivingEntity aimed = null;
        if (mc.crosshairTarget instanceof EntityHitResult ehr) {
            aimed = validTarget(ehr.getEntity(), mc.player);
        }
        if (aimed == null) {
            aimed = validTarget(mc.targetedEntity, mc.player);
        }
        if (aimed != null) {
            select(aimed, AIM_HOLD);
        }

        if (entityId != -1) {
            if (holdTicks > 0) holdTicks--;
            Entity e = mc.world.getEntityById(entityId);
            if (validTarget(e, mc.player) == null || holdTicks <= 0) {
                entityId = -1;
                holdTicks = 0;
            }
        }
    }

    public void onAttack(Entity e, long ignoredNow) {
        MinecraftClient mc = MinecraftClient.getInstance();
        LivingEntity le = validTarget(e, mc.player);
        if (le != null) {
            select(le, HIT_HOLD);
        }
    }

    private void select(LivingEntity e, int ticks) {
        holdTicks = (e.getId() == entityId) ? Math.max(holdTicks, ticks) : ticks;
        entityId = e.getId();
    }

    private static LivingEntity validTarget(Entity e, Entity self) {
        if (!(e instanceof LivingEntity le)) return null;
        if (e == self || e instanceof ArmorStandEntity) return null;
        return le.isAlive() ? le : null;
    }

    public LivingEntity resolve(MinecraftClient mc) {
        if (entityId == -1 || mc.world == null) return null;
        return validTarget(mc.world.getEntityById(entityId), mc.player);
    }
}
