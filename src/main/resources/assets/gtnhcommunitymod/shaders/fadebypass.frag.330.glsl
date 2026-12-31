#version 330 core

uniform sampler2D u_Texture;
uniform vec4 u_Tint;
uniform float u_AlphaCutoff;

// The force field tube, for the ring glass to measure itself against: the centre of its first slice, the way it runs,
// and its radius and length.
uniform vec3 u_TubeBase;
uniform vec3 u_TubeAxis;
uniform vec2 u_TubeSpan;
// What this draw keeps: 0 everything, 1 only what lies behind the force field, 2 only what lies in front of it.
uniform float u_GlassSide;
// The force field sphere of the second shape, for the sail glass to measure itself against: its middle and its
// radius. A radius of nothing means there is no sphere, and the tube is what counts.
uniform vec3 u_SphereCentre;
uniform float u_SphereRadius;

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

// Whether the line of sight from the eye, which is the origin, enters the sphere before it reaches the fragment.
bool sightEntersSphere(vec3 fragment) {
    float a = dot(fragment, fragment);
    float b = -2.0 * dot(fragment, u_SphereCentre);
    float c = dot(u_SphereCentre, u_SphereCentre) - u_SphereRadius * u_SphereRadius;
    float discriminant = b * b - 4.0 * a * c;
    // The sight is no length at all, or never comes near the sphere.
    if (a < 0.000001 || discriminant < 0.0) return false;
    float root = sqrt(discriminant);
    // From outside the sphere the wall is where the sight enters it; from inside, where it leaves it.
    float t = c > 0.0 ? (-b - root) / (2.0 * a) : (-b + root) / (2.0 * a);
    return t > 0.0 && t < 1.0;
}

void main() {
    vec4 color = texture(u_Texture, v_TexCoord) * u_Tint;
    // Texels below the cutoff are thrown away instead of blended, so they never reach the depth buffer either.
    if (color.a < u_AlphaCutoff) discard;
    // Behind the force field is behind the sphere where there is one, and behind the tube where there is not.
    bool behind = u_SphereRadius > 0.0 ? sightEntersSphere(v_WorldPos) : sightEntersTube(v_WorldPos);
    // 1 keeps what lies behind the force field and drops the rest, 2 the other way round.
    if (u_GlassSide > 0.5 && (u_GlassSide < 1.5) != behind) discard;
    fragColor = color;
}
