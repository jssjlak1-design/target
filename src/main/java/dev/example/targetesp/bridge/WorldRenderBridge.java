package dev.example.targetesp.bridge;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import java.util.function.Consumer;

/** Единственное место, зависящее от того, КУДА в кадре мира мы встраиваемся. */
public final class WorldRenderBridge {
    private static final FrameInput IN = new FrameInput();
    private static final Quaternionf Q = new Quaternionf();

    private WorldRenderBridge() {}

    public static void install(Consumer<FrameInput> sink) {
        // VERIFY-1.21.11: имя события и момент (после геометрии/translucent, до UI), доступ к projectionMatrix()
        WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null || mc.player == null) return;
            Camera cam = mc.gameRenderer.getCamera();           // VERIFY-1.21.11
            Vec3d cp = cam.getCameraPos();                       // VERIFY-1.21.11 (в старых Yarn: getPos())
            FrameInput in = IN;
            in.mc = mc; in.camX = cp.x; in.camY = cp.y; in.camZ = cp.z;
            in.proj.set(ctx.projectionMatrix());                 // VERIFY-1.21.11
            in.view.rotation(cam.getRotation().conjugate(Q));    // world → view (только поворот)
            // строки view-матрицы = базис камеры в мировых осях
            in.right.set(in.view.m00(), in.view.m10(), in.view.m20());
            in.up.set(in.view.m01(), in.view.m11(), in.view.m21());
            in.forward.set(-in.view.m02(), -in.view.m12(), -in.view.m22());
            RenderTickCounter rtc = mc.getRenderTickCounter();
            in.tickProgress = rtc.getTickProgress(false);        // VERIFY-1.21.11
            in.dt = rtc.getDynamicDeltaTicks() / 20f;            // VERIFY-1.21.11
            in.time = (mc.world.getTime() + in.tickProgress) / 20f;
            sink.accept(in);
        });
    }
}
