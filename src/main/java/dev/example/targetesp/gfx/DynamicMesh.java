package dev.example.targetesp.gfx;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.system.MemoryUtil;
import java.nio.ByteBuffer;
import java.nio.ShortBuffer;
import java.util.function.Consumer;

/** Динамический VBO (пишется каждый кадр в один и тот же GpuBuffer) + статический IBO. */
final class DynamicMesh implements AutoCloseable {
    final GpuBuffer vbo, ibo;
    final MeshWriter writer;

    DynamicMesh(String label, int maxVerts, int maxIdx, Consumer<ShortBuffer> indexFiller) {
        var dev = RenderSystem.getDevice();
        // VERIFY-1.21.11: createBuffer(Supplier<String>, int usage, long|int size)
        vbo = dev.createBuffer(() -> label + " vbo", GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST,
                (long) maxVerts * MeshWriter.STRIDE);
        ByteBuffer ib = MemoryUtil.memAlloc(maxIdx * 2);
        indexFiller.accept(ib.asShortBuffer());
        ib.position(0).limit(maxIdx * 2);
        // VERIFY-1.21.11: createBuffer(Supplier<String>, int usage, ByteBuffer data)
        ibo = dev.createBuffer(() -> label + " ibo", GpuBuffer.USAGE_INDEX, ib);
        MemoryUtil.memFree(ib);
        writer = new MeshWriter(maxVerts);
    }

    void upload(CommandEncoder enc) {
        ByteBuffer b = writer.finish();
        enc.writeToBuffer(vbo.slice(0, b.remaining()), b); // VERIFY-1.21.11: writeToBuffer(GpuBufferSlice, ByteBuffer)
    }

    @Override public void close() { vbo.close(); ibo.close(); writer.free(); }
}
