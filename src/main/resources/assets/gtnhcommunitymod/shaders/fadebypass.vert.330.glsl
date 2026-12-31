#version 330 core

in vec3 a_Position;
in vec2 a_UV;

uniform mat4 u_MVP;
// The model matrix on its own: u_MVP already has the view folded in, and the ring glass needs where it is in the
// world to be sorted against the force field tube.
uniform mat4 u_WorldMatrix;
uniform vec2 u_UVScale;

out vec2 v_TexCoord;
out vec3 v_WorldPos;

void main() {
    v_TexCoord = a_UV * u_UVScale;
    // Where the vertex ends up with the eye at the origin.
    v_WorldPos = (u_WorldMatrix * vec4(a_Position, 1.0)).xyz;
    gl_Position = u_MVP * vec4(a_Position, 1.0);
}
