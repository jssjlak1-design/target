#version 330 core
#moj_import <targetesp:frame.glsl>
in vec3 Position; in vec2 UV0; in vec4 Color;
out vec2 vUV; out vec4 vLocal; out float vDepth;
void main() {
    vec4 vp = uView * vec4(Position, 1.0);
    float e = abs(Color.y * 2.0 - 1.0);
    vp.xy += vec2(sin(Position.y * 7.0 + uP0.x * 2.0), cos(Position.x * 5.0 + uP0.x * 1.7)) * 0.010 * e;
    gl_Position = uProj * vp;
    vUV = UV0; vLocal = Color; vDepth = -vp.z;
}
