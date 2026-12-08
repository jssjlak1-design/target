#version 330 core
#moj_import <targetesp:frame.glsl>
in vec2 vUV; in vec4 vLocal; in float vDepth;
out vec4 fragColor;

float caustic(vec2 p, float t) {
    float s = 0.0; vec2 q = p;
    for (int i = 0; i < 4; i++) {
        float fi = float(i);
        q += 0.45 * vec2(sin(q.y * 1.9 + t * (0.8 + 0.3 * fi) + fi), cos(q.x * 1.7 - t * (0.6 + 0.2 * fi) + fi * 1.7));
        s += 1.0 - abs(sin(q.x * 2.3) * cos(q.y * 2.1));
    }
    return pow(clamp(s * 0.25, 0.0, 1.0), 6.0) * 3.0;
}
void main() {
    float t = uP0.x;
    float edge = abs(vUV.y * 2.0 - 1.0);
    vec2 p = vec2(vUV.x * 16.0, vUV.y * 3.2);
    float sh = edge * 0.45 * (1.0 + uP0.z * 0.8);               // сдвиг растёт к краю и при ударе
    vec3 c = vec3(caustic(p + vec2(sh, 0.0), t), caustic(p, t), caustic(p - vec2(sh, 0.0), t));
    vec3 base = mix(uColorA.rgb, uColorB.rgb, 0.5 + 0.5 * sin(vUV.x * 12.566 + t * 0.8));
    vec3 col = base * 0.30 + base * c * 1.2 + c * edge * 0.35;
    float shape = smoothstep(1.0, 0.55, edge) * smoothstep(0.0, 0.25, vLocal.z);
    col = mix(col, uColorHit.rgb * (0.6 + c), uP0.w * 0.65);
    col *= 1.0 + max(uP0.z, 0.0) * 0.8;
    float a = (0.22 + 0.78 * clamp(max(c.r, max(c.g, c.b)), 0.0, 1.0)) * shape * uP0.y;
    fragColor = vec4(col, a);
}
