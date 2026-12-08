package dev.example.targetesp.anim;

public final class Spring3 {
    public final Spring x, y, z;
    public Spring3(float k, float ratio) { x = new Spring(k, ratio); y = new Spring(k, ratio); z = new Spring(k, ratio); }
    public void step(float dt) { x.step(dt); y.step(dt); z.step(dt); }
    public void snapZero() { x.snap(0); y.snap(0); z.snap(0); }
}
