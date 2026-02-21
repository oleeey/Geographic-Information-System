#version 120

#define PI 3.14159265359
uniform float power;
uniform int maxIterations;

varying vec2 c;

uniform int colorMode;

// Do NOT change function signatures

vec2 complexPow(in vec2 z, in float k) {
    // TODO:
    // Implement the complex power function.
    // Use polar coordinates: calculate the magnitude and angle of 'z' with 'length(z)' and 'atan'.
    // Then apply the power transformation and reconstruct the complex number with 'cos' and 'sin'.
    float magnitude = length(z);
    float angle = atan(z.y, z.x);

    magnitude = pow(magnitude, k);
    angle = k * angle;

    return vec2(magnitude * cos(angle), magnitude * sin(angle));
}

#define RGB(r, g, b) (vec4((r) / 255.f, (g) / 255.f, (b) / 255.f, 1))
const vec4 BLACK = vec4(0, 0, 0, 1);
const vec4 WHITE = vec4(1, 1, 1, 1);
const vec4 ORANGE = RGB(232, 111, 37);
const vec4 PURPLE = RGB(165, 113, 230);

void colorFade(in int iteration) {
    // TODO
    float percent = float(iteration) / maxIterations;

    if (percent <= .10f) gl_FragColor = WHITE;
    else if (percent <= .33f) gl_FragColor = ORANGE;
    else if (percent <= .67f) gl_FragColor = PURPLE;
    else gl_FragColor = BLACK;
}

void setPixelColor(in int iteration) {
    // TODO
    if (colorMode == 0) {
        gl_FragColor = iteration == maxIterations ? BLACK : WHITE;
    } else if (colorMode == 1) {
        colorFade(iteration);
    }
}

vec2 rotate(vec2 p, float angle) {
    // TODO
    return p;
}

void main() {
    // TODO:
    // Implement the Mandelbrot/Julia-like iteration algorithm.
    // Set up 'z' and iterate up to 'maxIterations'. In each iteration,
    // apply 'complexPow' and check if the magnitude exceeds 2.0.
    // Break the loop when the threshold is reached.

    // TODO:
    // Set the final color based on whether the maximum iterations were reached.
    // Use grayscale: white if the point diverged, black if it didn't.
    gl_FragColor = vec4(1, 0, 0, 1);

    vec2 z = vec2(0, 0);
    int i = 0;
    for (; i < maxIterations; i++) {
        z = complexPow(z, power) + c;
        if (length(z) >= 2) break;
    }

    setPixelColor(i);
}
