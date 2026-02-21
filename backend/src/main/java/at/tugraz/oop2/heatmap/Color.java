package at.tugraz.oop2.heatmap;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Maxim (c) 2026 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 11.01.2026 01:06
 */
public final class Color {
    private final byte red;
    private final byte green;
    private final byte blue;

    public Color(int red, int green, int blue) {
        this.red = (byte) (red & 0xFF);
        this.green = (byte) (green & 0xFF);
        this.blue = (byte) (blue & 0xFF);
    }

    public int getRed() {
        return Byte.toUnsignedInt(red);
    }

    public int getGreen() {
        return Byte.toUnsignedInt(green);
    }

    public int getBlue() {
        return Byte.toUnsignedInt(blue);
    }

    /**
     * Never perform math on an sRGB color space.
     * Instead, use this gamma-corrected linear sRGB color space.
     */
    @Getter
    @AllArgsConstructor
    public static class LinearColor {
        private final float red;
        private final float green;
        private final float blue;

        public static final float GAMMA = 1.f; //2.2f;

        public LinearColor(Color color) {
            this.red = (float) Math.pow(Byte.toUnsignedInt(color.red) / 255.f, GAMMA);
            this.green = (float) Math.pow(Byte.toUnsignedInt(color.green) / 255.f, GAMMA);
            this.blue = (float) Math.pow(Byte.toUnsignedInt(color.blue) / 255.f, GAMMA);
        }
    }

    public Color(LinearColor color) {
        this.red = (byte) (Math.pow(color.red, 1 / LinearColor.GAMMA) * 255);
        this.green = (byte) (Math.pow(color.green, 1 / LinearColor.GAMMA) * 255);
        this.blue = (byte) (Math.pow(color.blue, 1 / LinearColor.GAMMA) * 255);
    }

    public LinearColor getLinearColor() {
        return new LinearColor(this);
    }

    /**
     * Linearly interpolate between two colors
     * @param a first color
     * @param b second color
     * @param t interpolation value
     * @return interpolated color
     */
    public static Color lerp(Color a, Color b, float t) {
        t = t > 1.f ? 1.f : t < 0.f ? 0.f : t;  // clamp [1,0]

        LinearColor aLin = a.getLinearColor();
        LinearColor bLin = b.getLinearColor();

        // A + t * (B - A)
        LinearColor interpolated = new LinearColor(
                aLin.red + t * (bLin.red - aLin.red),
                aLin.green + t * (bLin.green - aLin.green),
                aLin.blue + t * (bLin.blue - aLin.blue)
        );

        return new Color(interpolated);
    }
}
