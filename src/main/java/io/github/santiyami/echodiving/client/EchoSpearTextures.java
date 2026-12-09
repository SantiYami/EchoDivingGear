package io.github.santiyami.echodiving.client;

import com.mojang.blaze3d.platform.NativeImage;

import java.nio.charset.StandardCharsets;

/**
 * Builds the animated Echo Spear textures from VanillaBackport's netherite spear textures, in the style of
 * Create: Deep Dark's Echo Sword: the spearhead gets the sword's 12-step teal glow that runs along the blade,
 * with the sword's dark outline and grey collar, and the shaft gets the sword's leather browns.
 * Nothing is copied from either mod: only the color recipe ships with this mod.
 */
final class EchoSpearTextures {
    /** The Echo Sword's frame order: its 12 frames play backwards, 2 ticks each. */
    static final byte[] MCMETA = "{\"animation\":{\"frametime\":2,\"frames\":[11,10,9,8,7,6,5,4,3,2,1,0]}}"
            .getBytes(StandardCharsets.UTF_8);
    private static final int FRAMES = 12;

    /** The glow, darkest to brightest, matching the Echo Sword's blade. */
    private static final int[][] GLOW = {
            {5, 16, 16}, {9, 28, 28}, {11, 34, 34}, {14, 43, 43}, {21, 64, 64}, {23, 70, 70},
            {28, 85, 85}, {32, 97, 97}, {36, 109, 109}, {44, 131, 131}, {45, 135, 135}, {49, 148, 148}};
    private static final int[] OUTLINE = {11, 32, 32};
    private static final int[] COLLAR_LIGHT = {45, 45, 45};
    private static final int[] COLLAR_DARK = {33, 33, 33};
    private static final int[] SHAFT_EDGE = {53, 26, 12};
    private static final int[] SHAFT_LIGHT = {134, 72, 41};
    private static final int[] SHAFT_MID = {84, 42, 20};
    private static final int[] SHAFT_SHADOW = {33, 22, 16};
    private static final int[] GRIP_LIGHT = {58, 58, 58};
    private static final int[] GRIP_DARK = {33, 33, 33};

    private EchoSpearTextures() {}

    /**
     * @param src    VanillaBackport's netherite spear texture (16x16 icon or 32x32 held texture)
     * @param inHand true for the held texture, whose tip is at the top left; the icon's tip is at the top right
     * @return a vertical strip of 12 frames
     */
    static NativeImage build(NativeImage src, boolean inHand) {
        int w = src.getWidth();
        int h = src.getHeight();
        NativeImage out = new NativeImage(w, h * FRAMES, true);
        for (int frame = 0; frame < FRAMES; frame++) {
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int abgr = src.getPixelRGBA(x, y);
                    int a = abgr >>> 24;
                    int[] rgb = a == 0 ? null : recolor(abgr & 0xFF, (abgr >> 8) & 0xFF, (abgr >> 16) & 0xFF, x, y, inHand, frame);
                    out.setPixelRGBA(x, frame * h + y, rgb == null ? 0 : (a << 24) | (rgb[2] << 16) | (rgb[1] << 8) | rgb[0]);
                }
            }
        }
        return out;
    }

    private static int[] recolor(int r, int g, int b, int x, int y, boolean inHand, int frame) {
        // Scaled for the 32px held texture, so both textures map the same parts of the spear.
        boolean head = inHand ? x + y <= 17 && y <= 9 : x - y >= 4 && y <= 7;
        int rgb = (r << 16) | (g << 8) | b;
        switch (rgb) {
            // The netherite spearhead's greys: the glow, travelling from the tip down the blade.
            case 0x867B86, 0x5D565D, 0x584E56, 0x4B3F46, 0x3C3232, 0x31292A, 0x51444E -> {
                if (head) {
                    int distanceFromTip = inHand ? x + y : 15 - (x - y);
                    return GLOW[Math.floorMod(frame - distanceFromTip + 1, FRAMES)];
                }
                return r > 70 ? COLLAR_LIGHT : COLLAR_DARK;
            }
            case 0x4A2940 -> { // purple rim of the head
                return OUTLINE;
            }
            case 0x231012 -> { // darkest outline
                return head ? OUTLINE : SHAFT_SHADOW;
            }
            case 0x2F2122 -> { // shaft edge, and the collar where the head meets the shaft
                return head || (inHand && y < 9) ? COLLAR_LIGHT : SHAFT_EDGE;
            }
            case 0x734543 -> {
                return SHAFT_LIGHT;
            }
            case 0x603432 -> {
                return SHAFT_MID;
            }
            case 0x434043 -> {
                return GRIP_LIGHT;
            }
            case 0x3B393B -> {
                return GRIP_DARK;
            }
            default -> {
                // A color this recipe does not know (VanillaBackport changed its art): keep the shape readable.
                if (head) {
                    return GLOW[Math.floorMod(frame - (inHand ? x + y : 15 - (x - y)) + 1, FRAMES)];
                }
                return (r + g + b) / 3 > 80 ? SHAFT_LIGHT : SHAFT_MID;
            }
        }
    }
}
