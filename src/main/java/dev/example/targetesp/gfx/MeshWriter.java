package dev.example.targetesp.gfx;

import org.lwjgl.system.MemoryUtil;
import java.nio.ByteBuffer;

/** Пишет вершины прямо в один заранее выделенный direct-буфер: 24 байта = pos(3f) + uv(2f) + local(4 ubyte, 0..1). */
public final class MeshWriter {
    public static final int STRIDE = 24;
    private final ByteBuffer buf;
    private final int max;
    private int count;

    MeshWriter(int maxVerts) { max = maxVerts; buf = MemoryUtil.memAlloc(maxVerts * STRIDE); }

    void begin() { count = 0; buf.clear(); }

    public int vertex(float x, float y, float z, float u, float v, float a, float b, float c, float d) {
        if (count >= max) throw new IllegalStateException("mesh overflow");
        int o = count * STRIDE;
        buf.putFloat(o, x).putFloat(o + 4, y).putFloat(o + 8, z).putFloat(o + 12, u).putFloat(o + 16, v);
        buf.put(o + 20, pack(a)).put(o + 21, pack(b)).put(o + 22, pack(c)).put(o + 23, pack(d));
        return count++;
    }
    private static byte pack(float f) { return (byte) Math.round((f < 0f ? 0f : Math.min(f, 1f)) * 255f); }

    public int count() { return count; }
    ByteBuffer finish() { buf.limit(count * STRIDE).position(0); return buf; }
    void free() { MemoryUtil.memFree(buf); }
}
