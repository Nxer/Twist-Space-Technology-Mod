#version 120

attribute vec3 a_Position;
attribute vec2 a_UV;

varying vec2 v_TexCoord;
varying vec3 v_WorldPos;

uniform mat4 u_ModelMatrix;
uniform vec2 u_UVScale;

void main() {
    vec4 world = u_ModelMatrix * vec4(a_Position, 1.0);
    v_TexCoord = a_UV * u_UVScale;
    // Where the vertex ends up with the eye at the origin. The ring glass is sorted against the force field tube by it.
    v_WorldPos = world.xyz;
    gl_Position = gl_ModelViewProjectionMatrix * world;
}
