package dev.example.targetesp.effects;

import dev.example.targetesp.anim.*;
import dev.example.targetesp.gfx.*;
import dev.example.targetesp.target.*;

/** 1. Prism Caustics — изогнутая лента-«пояс» вокруг силуэта (бочкообразный профиль, наклон «перевязью»). */
public final class PrismCausticsEffect extends ShaderEffect {
    private static final int NU = 56, NV = 6;
    private static final Palette PAL = Palette.hex(0x39C6FF, 0xFF4FD8, 0xFFF2B0);
    private final Spring swell = new Spring(120f, 0.30f);
    private final Spring sway = new Spring(30f, 0.80f);

    public PrismCausticsEffect() {
        super("prism", ADDITIVE, (NU + 1) * (NV + 1), NU * NV * 6, s -> Idx.grid(s, NU, NV));
    }
    @Override public Palette palette() { return PAL; }

    @Override protected void update(TargetFrame f) {
        if (f.hitPulse) { swell.velocity += 12f; sway.velocity += 3.5f; }
        swell.target = 0f; swell.step(f.dt);
        sway.target = 0.35f * (float) Math.sin(f.time * 0.6f); sway.step(f.dt);
    }

    @Override protected int build(TargetFrame f, MeshWriter w) {
        float R = f.radius * 1.2f + 0.34f, hh = f.height;
        float theta0 = f.time * 0.5f + sway.value * 2f;
        float arc = Mathx.TAU * 0.8f;
        float sw = Math.max(-0.3f, swell.value);
        for (int j = 0; j <= NV; j++) {
            float v = j / (float) NV, sv = (float) Math.sin(Math.PI * v);
            for (int i = 0; i <= NU; i++) {
                float u = i / (float) NU, th = theta0 + u * arc;
                float cs = (float) Math.cos(th), sn = (float) Math.sin(th);
                float rr = R * (1f + 0.12f * sv + 0.25f * sw * sv);
                float y = f.center.y + (v - 0.5f) * hh * 0.5f + sn * 0.14f * hh
                        + (float) Math.sin(th * 2f + f.time * 1.1f) * 0.05f * hh;
                w.vertex(f.center.x + cs * rr, y, f.center.z + sn * rr, u, v, u, v, (float) Math.sin(Math.PI * u), 0f);
            }
        }
        return NU * NV * 6;
    }
}
