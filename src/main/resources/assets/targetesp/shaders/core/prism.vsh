#version 330 core
#moj_import <targetesp:frame.glsl>
in vec3 Position; in vec2 UV0; in vec4 Color;
out vec2 vUV; out vec4 vLocal; out float vDepth;

void main() {
    vec2 pts[3] = vec2[3](
        vec2(-0.6, -0.6),
        vec2( 0.6, -0.6),
        vec2( 0.0,  0.6)
    );
    gl_Position = vec4(pts[gl_VertexID % 3], 0.0, 1.0);
    vUV = UV0;
    vLocal = vec4(1.0);
    vDepth = 1.0;
}
