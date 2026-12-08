package dev.example.targetesp.anim;

/** Затухающая пружина. Подшаги 1/240 с — стабильна при низком FPS. */
public final class Spring {
    public float value, velocity, target, stiffness, damping;
    public Spring(float stiffness, float dampingRatio) {
        this.stiffness = stiffness;
        this.damping = 2f * dampingRatio * (float) Math.sqrt(stiffness);
    }
    public void step(float dt) {
        float rem = Math.min(dt, 0.1f);
        while (rem > 1e-6f) {
            float h = Math.min(rem, 1f / 240f);
            velocity += (stiffness * (target - value) - damping * velocity) * h;
            value += velocity * h;
            rem -= h;
        }
    }
    public void snap(float v) { value = target = v; velocity = 0f; }
}
