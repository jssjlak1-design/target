package dev.example.targetesp;

import dev.example.targetesp.bridge.FrameInput;
import dev.example.targetesp.effects.*;
import dev.example.targetesp.gfx.ShaderEffect;
import dev.example.targetesp.input.*;
import dev.example.targetesp.target.*;

public final class EffectHost implements AutoCloseable {
    private final ModeManager modes;
    private final TargetTransitionManager transitions;
    private final ShaderEffect[] fx = {          // индекс = Mode.ordinal() - 1
        new PrismCausticsEffect(), new GravityLensEffect(), new OrigamiShardsEffect(),
        new SilkRibbonEffect(), new EclipseRimEffect()
    };

    public EffectHost(ModeManager modes, TargetTransitionManager transitions) {
        this.modes = modes; this.transitions = transitions;
    }

    public void render(FrameInput in) {
        Mode m = modes.get();
        if (m == Mode.OFF) return;
        ShaderEffect e = fx[m.ordinal() - 1];
        TargetFrame f = transitions.update(in, e.palette());
        if (f != null) e.render(f, in.proj, in.view);
    }

    @Override public void close() { for (ShaderEffect e : fx) e.close(); }
}
