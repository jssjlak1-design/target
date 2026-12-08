#version 330 core
#moj_import <targetesp:frame.glsl>
in vec2 vUV; in vec4 vLocal; in float vDepth;
out vec4 fragColor;
void main() {
    vec2 p = vUV;
    float r = length(p);
    vec2 D = vec2(uP1.x, uP1.y);                 // направление света в плоскости биллборда
    float shift = uP1.z;
    float m = 0.30 + uP2.y;                      // радиус «луны» (пружинит при ударе)
    float moon = 1.0 - smoothstep(m - 0.012, m + 0.012, r);
    float lit = 1.0 - smoothstep(m * 1.16 - 0.012, m * 1.16 + 0.012, length(p - D * m * shift));
    float crescent = lit * (1.0 - moon);         // полумесяц: диск света минус луна
    float side = 0.5 + 0.5 * dot(normalize(p + 1e-5), D);
    float ang = atan(p.y, p.x);
    float corona = exp(-(r - m) * 5.5) * (1.0 - moon) * (0.35 + 0.65 * side) * (1.0 + 0.25 * sin(ang * 9.0 + uP0.x * 0.6));
    float rim = exp(-pow((r - m * 1.03) * 55.0, 2.0)) * uP2.x * (0.4 + 0.6 * side);
    vec3 glow = uColorA.rgb * corona * 1.2
              + mix(uColorB.rgb, vec3(1.0), 0.5) * crescent * 2.2
              + uColorHit.rgb * rim * 3.0;
    float edgeFade = 1.0 - smoothstep(0.82, 1.0, r);
    glow *= edgeFade * uP0.y;
    float a = moon * 0.8 * uP0.y;
    fragColor = vec4(glow, a);
}
