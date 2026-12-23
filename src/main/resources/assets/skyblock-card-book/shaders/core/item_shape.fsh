#version 330

// Fills the shape of a picture with one colour. The game has already multiplied item colours by their alpha.
uniform sampler2D Sampler0;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    float alpha = texture(Sampler0, texCoord0).a * vertexColor.a;
    if (alpha == 0.0) {
        discard;
    }
    fragColor = vec4(vertexColor.rgb * alpha, alpha);
}
