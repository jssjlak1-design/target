#version 330 core
#moj_import <targetesp:frame.glsl>
in vec2 vUV; in vec4 vLocal; in float vDepth;
out vec4 fragColor;
void main() {
    float u = vLocal.x;
    float cr = 1.0 - abs(vUV.y);
    float t = uP0.x;
    vec3 base = mix(uColorB.rgb, uColorA.rgb, smoothstep(0.0, 0.7, u));
    float fiber = 0.5 + 0.5 * sin(vUV.y * 40.0 + u * 7.0);
    float sheen = pow(0.5 + 0.5 * sin(u * 36.0 - t * 3.0), 10.0) * cr;     // анизотропный блик вдоль нити
    vec3 col = base * (0.45 + 0.55 * cr) * (0.8 + 0.2 * fiber) + vec3(sheen * 0.6);
    col = mix(col, uColorHit.rgb * (0.7 + 0.5 * cr), uP0.w * 0.7);
    float a = smoothstep(0.0, 0.22, cr) * pow(1.0 - u, 0.8) * uP0.y;
    fragColor = vec4(col, a);
}
