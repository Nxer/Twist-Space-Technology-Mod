#version 330 core

uniform sampler2D u_Texture;
uniform vec4 u_Tint;
uniform float u_AlphaCutoff;

// The force field tube, for the ring glass to measure itself against: the centre of its first slice, the way it runs,
// and its radius and length.
uniform vec3 u_TubeBase;
uniform vec3 u_TubeAxis;
uniform vec2 u_TubeSpan;
// What this draw keeps: 0 everything, 1 only what lies behind the tube, 2 only what lies in front of it.
uniform float u_GlassSide;

in vec2 v_TexCoord;
in vec3 v_WorldPos;

layout(location = 0) out vec4 fragColor;

// Whether the line of sight from the eye, which is the origin, enters the tube before it reaches the fragment.
bool sightEntersTube(vec3 fragment) {
    float eyeAlong = dot(u_TubeBase, u_TubeAxis);
    vec3 fragmentAcross = fragment - dot(fragment, u_TubeAxis) * u_TubeAxis;
    vec3 eyeAcross = u_TubeBase - eyeAlong * u_TubeAxis;
    float a = dot(fragmentAcross, fragmentAcross);
    float b = -2.0 * dot(fragmentAcross, eyeAcross);
    float c = dot(eyeAcross, eyeAcross) - u_TubeSpan.x * u_TubeSpan.x;
    float discriminant = b * b - 4.0 * a * c;
    // The sight runs along the tube, or never comes near it.
    if (a < 0.000001 || discriminant < 0.0) return false;
    float root = sqrt(discriminant);
    // From outside the tube the wall is where the sight enters it; from inside, where it leaves it.
    float t = c > 0.0 ? (-b - root) / (2.0 * a) : (-b + root) / (2.0 * a);
    float along = t * dot(fragment, u_TubeAxis) - eyeAlong;
    return t > 0.0 && t < 1.0 && along >= 0.0 && along <= u_TubeSpan.y;
}

void main() {
    vec4 color = texture(u_Texture, v_TexCoord) * u_Tint;
    // Texels below the cutoff are thrown away instead of blended, so they never reach the depth buffer either.
    if (color.a < u_AlphaCutoff) discard;
    bool behind = sightEntersTube(v_WorldPos);
    // 1 keeps what lies behind the tube and drops the rest, 2 the other way round.
    if (u_GlassSide > 0.5 && (u_GlassSide < 1.5) != behind) discard;
    fragColor = color;
}
