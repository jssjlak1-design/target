package dev.example.targetesp.gfx;

import com.mojang.blaze3d.vertex.VertexFormatElement;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

public final class MeshWriter {
    public static final int STRIDE = ShaderEffect.FORMAT.getVertexSize();
    private static final int OFF_POS = ShaderEffect.FORMAT.getOffset(VertexFormatElement.POSITION);
    private static final int OFF_UV  = ShaderEffect.FORMAT.getOffset(VertexFormatElement.UV0);
    private static final int OFF_COL = ShaderEffect.FORMAT.getOffset(VertexFormatElement.COLOR);

    private final ByteBuffer buf;
    private final int max;
    private int count;

    MeshWriter(int maxVerts) {
        max = maxVerts;
        buf = MemoryUtil.memAlloc(maxVerts * STRIDE);
    }

    void begin() {
        count = 0;
        buf.clear();
    }

    public int vertex(float x, float y, float z, float u, float v, float a, float b, float c, float d) {
        if (count >= max) throw new IllegalStateException("mesh overflow");
        int o = count * STRIDE;
        buf.putFloat(o + OFF_POS, x);
        buf.putFloat(o + OFF_POS + 4, y);
        buf.putFloat(o + OFF_POS + 8, z);
        buf.putFloat(o + OFF_UV, u);
        buf.putFloat(o + OFF_UV + 4, v);
        buf.put(o + OFF_COL, pack(a));
        buf.put(o + OFF_COL + 1, pack(b));
        buf.put(o + OFF_COL + 2, pack(c));
        buf.put(o + OFF_COL + 3, pack(d));
        return count++;
    }

    private static byte pack(float f) {
        return (byte) Math.round((f < 0f ? 0f : Math.min(f, 1f)) * 255f);
    }

    public int count() {
        return count;
    }

    ByteBuffer finish() {
        buf.limit(count * STRIDE).position(0);
        return buf;
    }

    void free() {
        MemoryUtil.memFree(buf);
    }
}
