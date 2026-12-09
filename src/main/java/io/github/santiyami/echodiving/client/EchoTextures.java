package io.github.santiyami.echodiving.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import io.github.santiyami.echodiving.EchoDiving;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

/**
 * Builds the Echo diving textures from Create's netherite diving textures, read from Create's own jar, and the Echo
 * Spear's from VanillaBackport's netherite spear when that mod is installed.
 * No art from other mods is redistributed: this mod only ships the recipes (palette swaps plus a few original details).
 * It runs once per game session, when resources load, and takes a few milliseconds.
 */
public final class EchoTextures {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String CREATE = "assets/create/textures/";
    private static final String VANILLA_BACKPORT = "assets/minecraft/textures/";

    /** Our texture path (inside assets/echodiving/) -> how to build it. */
    private static final Map<String, Recipe> RECIPES = new LinkedHashMap<>();

    static {
        RECIPES.put("textures/block/echo_backtank.png", create("block/netherite_backtank.png", false, img -> {}));
        RECIPES.put("textures/item/echo_diving_helmet.png", create("item/netherite_diving_helmet.png", false, img -> {}));
        RECIPES.put("textures/item/echo_diving_boots.png", create("item/netherite_diving_boots.png", true, img -> {}));
        RECIPES.put("textures/models/armor/echo_diving_layer_1.png", create("models/armor/netherite_diving_layer_1.png", false, EchoTextures::glassVisor));
        RECIPES.put("textures/models/armor/echo_diving_layer_2.png", create("models/armor/netherite_diving_layer_2.png", false, img -> {}));
        RECIPES.put("textures/models/armor/echo_diving_arm.png", create("models/armor/netherite_diving_arm.png", false, img -> {}));
        // The Echo Spear exists only with VanillaBackport, whose netherite spear it is built from.
        RECIPES.put("textures/item/echo_spear.png", new Recipe("vanillabackport", VANILLA_BACKPORT + "item/netherite_spear.png",
                img -> EchoSpearTextures.build(img, false), EchoSpearTextures.MCMETA));
        RECIPES.put("textures/item/echo_spear_in_hand.png", new Recipe("vanillabackport", VANILLA_BACKPORT + "item/netherite_spear_in_hand.png",
                img -> EchoSpearTextures.build(img, true), EchoSpearTextures.MCMETA));
    }

    private static Map<String, byte[]> cache;

    private EchoTextures() {}

    /** Every file this mod builds: the textures, plus .mcmeta files for the animated ones. */
    public static synchronized Iterable<String> paths() {
        return built().keySet();
    }

    /** The bytes of one of our generated files, or null if it could not be built. */
    public static synchronized byte[] get(String path) {
        return built().get(path);
    }

    private static Map<String, byte[]> built() {
        if (cache == null) {
            cache = buildAll();
        }
        return cache;
    }

    private static Recipe create(String source, boolean boots, Consumer<NativeImage> details) {
        return new Recipe("create", CREATE + source, img -> {
            recolor(img, boots);
            details.accept(img);
            return img;
        }, null);
    }

    private static Map<String, byte[]> buildAll() {
        long start = System.nanoTime();
        Map<String, byte[]> out = new LinkedHashMap<>();
        for (Map.Entry<String, Recipe> entry : RECIPES.entrySet()) {
            Recipe recipe = entry.getValue();
            IModFileInfo mod = ModList.get().getModFileById(recipe.modId());
            if (mod == null) {
                if (recipe.modId().equals("create")) {
                    LOGGER.error("Echo Diving Gear: Create is not loaded, {} cannot be built", entry.getKey());
                }
                continue; // optional mods (VanillaBackport) simply skip their textures
            }
            Path source = mod.getFile().findResource(recipe.source());
            try (InputStream in = Files.newInputStream(source);
                 NativeImage img = NativeImage.read(NativeImage.Format.RGBA, in);
                 NativeImage result = recipe.build().apply(img)) {
                out.put(entry.getKey(), result.asByteArray());
                if (recipe.mcmeta() != null) {
                    out.put(entry.getKey() + ".mcmeta", recipe.mcmeta());
                }
            } catch (IOException | RuntimeException e) {
                LOGGER.error("Echo Diving Gear: could not build {} from {}'s {}", entry.getKey(), recipe.modId(), recipe.source(), e);
            }
        }
        LOGGER.info("Echo Diving Gear: built {} echo textures in {} ms", out.size(), (System.nanoTime() - start) / 1_000_000);
        return out;
    }

    // ---------------------------------------------------------------- palette swap

    // Each netherite color family gets its own Echo color. Stops are {brightness, r, g, b}.
    /** Netherite's brown-blacks (body, shadows) to sculk navy. */
    private static final int[][] NAVY = {{0, 2, 6, 10}, {20, 6, 13, 20}, {32, 9, 20, 30}, {45, 13, 28, 40}, {60, 18, 37, 52}, {75, 24, 47, 64}};
    /** Netherite's purple-grey plates to teal. */
    private static final int[][] TEAL = {{45, 12, 46, 52}, {60, 17, 62, 69}, {75, 23, 80, 87}, {90, 33, 99, 105}, {110, 52, 124, 128}, {130, 78, 150, 152}};
    /** Plain steel greys (shaft, helmet rings, rivets) to cold silver. */
    private static final int[][] STEEL = {{80, 74, 88, 96}, {100, 100, 116, 124}, {120, 128, 146, 152}, {140, 156, 174, 179}, {170, 190, 206, 210}, {255, 240, 250, 252}};
    /** Netherite's red straps and lights to ancient-city ivory. */
    private static final int[][] IVORY = {{25, 58, 52, 40}, {45, 110, 102, 82}, {60, 150, 142, 118}, {75, 186, 178, 152}, {100, 220, 214, 190}};
    /** Netherite's orange and yellow (the visor) to glowing cyan. */
    private static final int[][] GLOW = {
            {0, 0, 40, 50}, {50, 0, 92, 106}, {70, 0, 128, 140}, {85, 12, 165, 180}, {110, 41, 212, 235},
            {160, 80, 232, 245}, {200, 165, 250, 255}, {255, 235, 255, 255}};

    private static void recolor(NativeImage img, boolean boots) {
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int abgr = img.getPixelRGBA(x, y);
                int a = abgr >>> 24;
                if (a != 0) {
                    int[] rgb = recolorPixel(abgr & 0xFF, (abgr >> 8) & 0xFF, (abgr >> 16) & 0xFF, boots);
                    img.setPixelRGBA(x, y, pack(rgb[0], rgb[1], rgb[2], a));
                }
            }
        }
    }

    private static int[] recolorPixel(int r, int g, int b, boolean boots) {
        if (boots && r == 101 && g == 97 && b == 86) {
            return new int[] {80, 232, 245};   // glowing buckle
        }
        if (boots && r == 73 && g == 66 && b == 53) {
            return new int[] {12, 165, 180};   // buckle shade
        }
        return ramp(family(r, g, b), 0.299 * r + 0.587 * g + 0.114 * b);
    }

    /** Sorts a netherite color into its family by hue, lightness and saturation. */
    private static int[][] family(int r, int g, int b) {
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        int spread = max - min;
        double[] hls = hls(r, g, b, max, min);
        double h = hls[0];
        double l = hls[1];
        double s = hls[2];
        if (s >= 0.3 && spread > 40) {
            return (h < 0.04 || h > 0.9) && l < 0.45 ? IVORY : GLOW;
        }
        if (spread <= 4 || (h >= 0.3 && h <= 0.7)) {
            return l >= 0.3 ? STEEL : NAVY;
        }
        if ((h < 0.15 || h > 0.95) && l < 0.3) {
            return NAVY;
        }
        return TEAL;
    }

    /** Hue, lightness and saturation, each 0..1. */
    private static double[] hls(int r, int g, int b, int max, int min) {
        double mx = max / 255.0;
        double mn = min / 255.0;
        double d = mx - mn;
        double l = (mx + mn) / 2;
        if (d == 0) {
            return new double[] {0, l, 0};
        }
        double s = l <= 0.5 ? d / (mx + mn) : d / (2 - mx - mn);
        double h;
        if (max == r) {
            h = ((g - b) / 255.0 / d) / 6;
        } else if (max == g) {
            h = (2 + (b - r) / 255.0 / d) / 6;
        } else {
            h = (4 + (r - g) / 255.0 / d) / 6;
        }
        return new double[] {h < 0 ? h + 1 : h, l, s};
    }

    private static int[] ramp(int[][] stops, double brightness) {
        for (int i = 1; i < stops.length; i++) {
            int[] lo = stops[i - 1], hi = stops[i];
            if (brightness <= hi[0]) {
                double t = Math.clamp((brightness - lo[0]) / (hi[0] - lo[0]), 0.0, 1.0);
                return new int[] {lerp(lo[1], hi[1], t), lerp(lo[2], hi[2], t), lerp(lo[3], hi[3], t)};
            }
        }
        int[] last = stops[stops.length - 1];
        return new int[] {last[1], last[2], last[3]};
    }

    private static int lerp(int a, int b, double t) {
        return (int) Math.round(a + (b - a) * t);
    }

    private static int pack(int r, int g, int b, int a) {
        return (a << 24) | (b << 16) | (g << 8) | r;
    }

    // ---------------------------------------------------------------- original details

    /**
     * Replaces the flat orange visor slit with a cyan glass window, so the wearer's face shows through.
     * The helmet is one pixel larger than the head on every side, so texture rows 10..13 show the face from the
     * forehead to below the eyes, whether a skin draws them on face row 4 or 5.
     * The glass is mostly clear (cyan and skin tones would turn grey), with a cyan top edge and a small reflection.
     * Rendered as translucent by HumanoidArmorLayerMixin.
     */
    private static void glassVisor(NativeImage img) {
        if (img.getWidth() != 64 || img.getHeight() != 32) {
            return; // unexpected layout: keep the plain recolor
        }
        for (int y = 10; y <= 13; y++) {
            int light = y == 11 || y == 12 ? pack(28, 196, 218, 255) : pack(0, 104, 120, 255);
            img.setPixelRGBA(8, y, light);
            img.setPixelRGBA(15, y, light);
            for (int x = 9; x <= 14; x++) {
                img.setPixelRGBA(x, y, y == 10 ? pack(40, 220, 240, 95) : pack(40, 220, 240, 28));
            }
        }
        img.setPixelRGBA(9, 10, pack(225, 255, 255, 150));
        img.setPixelRGBA(10, 10, pack(225, 255, 255, 150));
        img.setPixelRGBA(9, 11, pack(225, 255, 255, 70));

        // Create also draws a 4x2 respirator on the outer (hat) layer, right over the eyes and nose (texture
        // x 42..45, y 12..13). Shrink it to a 2x1 mouthpiece at mouth height so the face stays visible.
        int mouthLeft = img.getPixelRGBA(43, 13);
        int mouthRight = img.getPixelRGBA(44, 13);
        for (int y = 12; y <= 13; y++) {
            for (int x = 42; x <= 45; x++) {
                img.setPixelRGBA(x, y, 0);
            }
        }
        img.setPixelRGBA(43, 13, mouthLeft);
        img.setPixelRGBA(44, 13, mouthRight);
    }

    /** The full id of the suit texture, used to render it translucent. */
    public static final net.minecraft.resources.ResourceLocation SUIT_TEXTURE = EchoDiving.id("textures/models/armor/echo_diving_layer_1.png");

    /**
     * @param build  turns the source image into ours; may return the same image or a new one
     * @param mcmeta animation metadata to serve next to the texture, or null
     */
    private record Recipe(String modId, String source, UnaryOperator<NativeImage> build, byte[] mcmeta) {}
}
