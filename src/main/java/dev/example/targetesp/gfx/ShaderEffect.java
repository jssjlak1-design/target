package dev.example.targetesp.gfx;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
// VERIFY-1.21.11: все пакеты выше (в Yarn часть классов может жить в net.minecraft.client.gl / net.minecraft.client.render)
import dev.example.targetesp.target.Palette;
import dev.example.targetesp.target.TargetFrame;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.ByteBuffer;
import java.nio.ShortBuffer;
import java.util.Arrays;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Consumer;

/**
 * База эффекта: свой RenderPipeline + свои GLSL + свой динамический GpuBuffer + свой RenderPass.
 * Состояние блендинга/depth/cull живёт только в конфигурации пайплайна.
 */
public abstract class ShaderEffect implements AutoCloseable {
    private static final Logger LOG = LoggerFactory.getLogger("targetesp");
    public static final String NS = "targetesp";

    protected static final BlendFunction ADDITIVE = new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE);
    protected static final BlendFunction ALPHA    = new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
    protected static final BlendFunction PREMULT  = new BlendFunction(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);

    // VERIFY-1.21.11: builder формата и константы элементов. «Локальные атрибуты эффекта» кодируются в COLOR (4 ubyte → vec4 0..1).
    public static final VertexFormat FORMAT = VertexFormat.builder()
            .add("Position", VertexFormatElement.POSITION)
            .add("UV0", VertexFormatElement.UV0)
            .add("Color", VertexFormatElement.COLOR)
            .build();

    private static final int UBO_SIZE = 64 + 64 + 16 * 6;

    private final String name;
    private final RenderPipeline pipeline;
    private final int maxVerts, maxIdx;
    private final Consumer<ShortBuffer> indexFiller;
    private DynamicMesh mesh;
    private GpuBuffer ubo;
    private ByteBuffer ubytes;
    private boolean logged;
    private int cooldown;
    private final float[] p1 = new float[4], p2 = new float[4];

    protected ShaderEffect(String name, BlendFunction blend, int maxVerts, int maxIdx, Consumer<ShortBuffer> indexFiller) {
        this.name = name; this.maxVerts = maxVerts; this.maxIdx = maxIdx; this.indexFiller = indexFiller;
        // VERIFY-1.21.11: имена методов билдера
        this.pipeline = RenderPipeline.builder()
                .withLocation(Identifier.of(NS, "pipeline/" + name))
                .withVertexShader(Identifier.of(NS, "core/" + name))      // assets/targetesp/shaders/core/<name>.vsh
                .withFragmentShader(Identifier.of(NS, "core/" + name))    // …/<name>.fsh
                .withVertexFormat(FORMAT, VertexFormat.DrawMode.TRIANGLES)
                .withBlend(blend)
                .withCull(false)
                .withDepthWrite(false)
                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                .withUniform("Frame", UniformType.UNIFORM_BUFFER)
                .build();
    }

    public abstract Palette palette();
    protected void update(TargetFrame f) {}
    protected abstract int build(TargetFrame f, MeshWriter w);          // возвращает число индексов
    protected void params(TargetFrame f, float[] p1, float[] p2) {}

    private void init() {
        var dev = RenderSystem.getDevice();
        var compiled = dev.precompilePipeline(pipeline);                 // VERIFY-1.21.11
        if (!compiled.isValid()) throw new IllegalStateException("shader compile failed: " + name);
        mesh = new DynamicMesh(name, maxVerts, maxIdx, indexFiller);
        ubo = dev.createBuffer(() -> name + " ubo", GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, (long) UBO_SIZE); // VERIFY-1.21.11
        ubytes = MemoryUtil.memAlloc(UBO_SIZE);
    }

    public final void render(TargetFrame f, Matrix4f proj, Matrix4f view) {
        if (cooldown > 0) { cooldown--; return; }
        try {
            if (mesh == null) init();
            update(f);
            MeshWriter w = mesh.writer;
            w.begin();
            int idx = build(f, w);
            if (idx <= 0) return;
            Arrays.fill(p1, 0f); Arrays.fill(p2, 0f);
            params(f, p1, p2);
            writeUniforms(f, proj, view);

            var enc = RenderSystem.getDevice().createCommandEncoder();
            mesh.upload(enc);
            enc.writeToBuffer(ubo.slice(0, UBO_SIZE), ubytes);           // VERIFY-1.21.11

            Framebuffer fb = MinecraftClient.getInstance().getFramebuffer();
            try (RenderPass pass = enc.createRenderPass(() -> "targetesp/" + name,
                    fb.getColorAttachmentView(), OptionalInt.empty(),    // VERIFY-1.21.11: getColorAttachmentView()
                    fb.getDepthAttachmentView(), OptionalDouble.empty())) {
                pass.setPipeline(pipeline);
                pass.setUniform("Frame", ubo);                           // VERIFY-1.21.11: GpuBuffer vs GpuBufferSlice
                pass.setVertexBuffer(0, mesh.vbo);
                pass.setIndexBuffer(mesh.ibo, VertexFormat.IndexType.SHORT);
                pass.drawIndexed(0, 0, idx, 1);                          // VERIFY-1.21.11: (baseVertex, firstIndex, count, instances)
            }
        } catch (Throwable t) {
            // шейдер/ресурсы не взлетели: логируем один раз, пропускаем кадры, повтор через ~5 с. Никаких ванильных подмен.
            if (!logged) { LOG.error("[targetesp] effect '{}' failed, frames skipped", name, t); logged = true; }
            closeGpu();
            cooldown = 300;
        }
    }

    private void writeUniforms(TargetFrame f, Matrix4f proj, Matrix4f view) {
        proj.get(0, ubytes);
        view.get(64, ubytes);
        Palette pal = f.palette;
        int o = 128;
        o = put4(o, pal.main().x, pal.main().y, pal.main().z, 1f);
        o = put4(o, pal.accent().x, pal.accent().y, pal.accent().z, 1f);
        o = put4(o, pal.flash().x, pal.flash().y, pal.flash().z, 1f);
        o = put4(o, f.time, f.alpha, f.hit, f.flash);
        o = put4(o, p1[0], p1[1], p1[2], p1[3]);
        put4(o, p2[0], p2[1], p2[2], p2[3]);
        ubytes.position(0).limit(UBO_SIZE);
    }
    private int put4(int o, float a, float b, float c, float d) {
        ubytes.putFloat(o, a).putFloat(o + 4, b).putFloat(o + 8, c).putFloat(o + 12, d);
        return o + 16;
    }

    private void closeGpu() {
        if (mesh != null) { mesh.close(); mesh = null; }
        if (ubo != null) { ubo.close(); ubo = null; }
        if (ubytes != null) { MemoryUtil.memFree(ubytes); ubytes = null; }
    }
    @Override public void close() { closeGpu(); }
}
