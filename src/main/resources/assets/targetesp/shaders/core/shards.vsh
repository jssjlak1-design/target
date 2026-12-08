#version 330 core
#moj_import <targetesp:frame.glsl>
in vec3 Position; in vec2 UV0; in vec4 Color;
out vec2 vUV; out vec4 vLocal; out float vDepth;
void main() {
    vec4 vp = uView * vec4(Position, 1.0);
    vp.xy += vec2(sin(uP0.x * 0.8 + Color.w * 6.28), cos(uP0.x * 0.6 + Color.w * 6.28)) * 0.015 * UV0.y;
    gl_Position = uProj * vp;
    vUV = UV0; vLocal = Color; vDepth = -vp.z;
}
