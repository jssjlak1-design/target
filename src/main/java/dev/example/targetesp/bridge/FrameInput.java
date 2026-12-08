package dev.example.targetesp.bridge;

import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Данные кадра, переиспользуемый объект. view — только поворот; позиции считаются camera-relative. */
public final class FrameInput {
    public MinecraftClient mc;
    public double camX, camY, camZ;
    public final Matrix4f proj = new Matrix4f(), view = new Matrix4f();
    public final Vector3f right = new Vector3f(), up = new Vector3f(), forward = new Vector3f();
    public float tickProgress, dt, time; // dt и time в секундах
}
