package dev.example.targetesp;

import dev.example.targetesp.bridge.WorldRenderBridge;
import dev.example.targetesp.input.*;
import dev.example.targetesp.target.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.util.ActionResult;

public final class TargetEspClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ModeManager modes = new ModeManager();
        TargetTracker tracker = new TargetTracker();
        TargetTransitionManager transitions = new TargetTransitionManager();
        EffectHost host = new EffectHost(modes, transitions);

        ModeControls.register(modes);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            ModeControls.tick(mc, modes);
            tracker.tick(mc);
            transitions.tick(tracker.resolve(mc));
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) tracker.onAttack(entity, world.getTime());
            return ActionResult.PASS;
        });

        WorldRenderBridge.install(host::render);
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> host.close());
    }
}
