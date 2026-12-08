package dev.example.targetesp.bridge;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

import java.util.function.Consumer;

public final class WorldRenderBridge {
    private static final long T0 = System.nanoTime();
    private static final FrameInput IN = new FrameInput();
    private static final Quaternionf Q = new Quaternionf();

    private WorldRenderBridge() {}

    public static void install(Consumer<FrameInput> sink) {
        WorldRenderEvents.END_MAIN.register(ctx -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null || mc.player == null) return;

            Camera cam = mc.gameRenderer.getCamera();
            Vec3d cp = ctx.worldState().cameraRenderState.pos;

            FrameInput in = IN;
            in.mc = mc;
            in.camX = cp.x;
            in.camY = cp.y;
            in.camZ = cp.z;

            float aspect = (float) mc.getWindow().getFramebufferWidth()
                    / Math.max(1, mc.getWindow().getFramebufferHeight());
            float fovDeg = mc.options.getFov().getValue();
            in.proj.identity().perspective(
                    fovDeg * MathHelper.RADIANS_PER_DEGREE,
                    aspect,
                    0.05f,
                    mc.gameRenderer.getFarPlaneDistance()
            );

            cam.getRotation().conjugate(Q);
            in.view.rotation(Q);
            in.right.set(in.view.m00(), in.view.m10(), in.view.m20());
            in.up.set(in.view.m01(), in.view.m11(), in.view.m21());
            in.forward.set(-in.view.m02(), -in.view.m12(), -in.view.m22());

            RenderTickCounter rtc = mc.getRenderTickCounter();
            in.tickProgress = rtc.getTickProgress(false);
            in.dt = rtc.getDynamicDeltaTicks() / 20f;
            in.time = (System.nanoTime() - T0) * 1.0e-9f;
            sink.accept(in);
        });
    }
}
