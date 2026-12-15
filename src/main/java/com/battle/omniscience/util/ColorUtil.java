package com.battle.omniscience.util;

/**
 * Helper for manipulating packed ARGB color ints.
 */
public final class ColorUtil {

    private ColorUtil() {
    }

    /**
     * Replaces the alpha channel of a packed ARGB color, clamping the alpha to 0-255.
     *
     * @param argb  the packed ARGB color
     * @param alpha the new alpha value (0-255, clamped if out of range)
     * @return the color with the replaced alpha channel
     */
    public static int withAlpha(int argb, int alpha) {
        int clampedAlpha = Math.max(0, Math.min(255, alpha));
        return (argb & 0x00FFFFFF) | (clampedAlpha << 24);
    }
}
