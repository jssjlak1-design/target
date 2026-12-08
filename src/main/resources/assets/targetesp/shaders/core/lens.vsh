#version 330 core
#moj_import <targetesp:frame.glsl>
in vec3 Position; in vec2 UV0; in vec4 Color;
out vec2 vUV; out vec4 vLocal; out float vDepth;
void main() {
    vec4 vp = uView * vec4(Position, 1.0);
    vp.xy *= 1.0 - 0.04 * Color.w;
    gl_Position = uProj * vp;
    vUV = UV0; vLocal = Color; vDepth = -vp.z;
}
