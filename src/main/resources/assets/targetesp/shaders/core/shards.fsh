#version 330 core
#moj_import <targetesp:frame.glsl>
in vec2 vUV; in vec4 vLocal; in float vDepth;
out vec4 fragColor;
void main() {
    vec3 b = vLocal.xyz;                       // барицентрика
    float seed = vLocal.w, light = vUV.x, depth = vUV.y;
    float fold = b.y - b.z;                    // сгиб вдоль медианы из вершины 0
    float facet = fold > 0.0 ? (0.55 + 0.60 * light) : (0.35 + 0.45 * (1.0 - light));
    vec3 base = mix(uColorA.rgb, uColorB.rgb, seed);
    vec3 col = base * facet;
    float edge = 1.0 - smoothstep(0.0, 0.07, min(b.x, min(b.y, b.z)));
    col += edge * 0.35 + exp(-abs(fold) * 40.0) * 0.25 * (1.0 - b.x);
    col = mix(col, uColorHit.rgb * (0.8 + 0.4 * facet), uP0.w * 0.75);
    float a = 0.88 * uP0.y * (0.55 + 0.45 * (1.0 - depth));
    fragColor = vec4(col, a);
}
