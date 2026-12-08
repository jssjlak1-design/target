package dev.example.targetesp;

import dev.example.targetesp.bridge.FrameInput;
import dev.example.targetesp.effects.*;
import dev.example.targetesp.gfx.ShaderEffect;
import dev.example.targetesp.input.*;
import dev.example.targetesp.target.*;
import net.minecraft.text.Text;

public final class EffectHost implements AutoCloseable {
    private final ModeManager modes;
    private final TargetTransitionManager transitions;
    private final ShaderEffect[] fx = {
        new PrismCausticsEffect(), new GravityLensEffect(), new OrigamiShardsEffect(),
        new SilkRibbonEffect(), new EclipseRimEffect()
    };
    private int probeTicks;

    public EffectHost(ModeManager modes, TargetTransitionManager transitions) {
        this.modes = modes;
        this.transitions = transitions;
    }

    public void render(FrameInput in) {
        Mode m = modes.get();
        if (m == Mode.OFF) return;
        ShaderEffect e = fx[m.ordinal() - 1];
        TargetFrame f = transitions.update(in, e.palette());

        if (++probeTicks == 120 && in.mc != null && in.mc.player != null) {
            probeTicks = 0;
            String msg = (f == null)
                    ? "[targetesp] mode=" + m + " target=null"
                    : String.format("[targetesp] mode=%s alpha=%.2f time=%.1f", m, f.alpha, f.time);
            in.mc.player.sendMessage(Text.literal(msg), false);
        }

        if (f != null) e.render(f, in.proj, in.view);
    }

    @Override
    public void close() {
        for (ShaderEffect e : fx) e.close();
    }
}
