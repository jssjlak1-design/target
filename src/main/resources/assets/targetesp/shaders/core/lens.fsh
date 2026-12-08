#version 330 core
#moj_import <targetesp:frame.glsl>
in vec2 vUV; in vec4 vLocal; in float vDepth;
out vec4 fragColor;
void main() {
    float t = vLocal.x, r = vLocal.y, bright = vLocal.z, wave = vLocal.w;   // r: 0=внутренний край, 1=внешний
    float core = pow(1.0 - r, 2.5);
    float halo = exp(-r * 3.0) * 0.35;
    float doppler = 0.85 + 0.15 * sin(t * 60.0 - uP0.x * 9.0);
    vec3 hot = mix(uColorB.rgb, uColorA.rgb, smoothstep(0.0, 0.7, r));
    vec3 col = hot * (0.35 + 1.8 * bright * core + halo) * doppler;
    col += uColorHit.rgb * (wave * 2.2 + uP0.w * core * 1.2);
    float a = smoothstep(0.0, 0.12, r) * smoothstep(1.0, 0.7, r) * (0.25 + 0.75 * bright) * uP0.y;
    fragColor = vec4(col, a);
}
