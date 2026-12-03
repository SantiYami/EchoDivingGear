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

/**
 * Builds the Echo diving textures from Create's netherite diving textures, read from Create's own jar.
 * Create's art is not redistributed: this mod only ships the recipe (a palette swap plus a few original details).
 * It runs once per game session, when resources load, and takes a few milliseconds.
 */
public final class EchoTextures {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String CREATE = "assets/create/textures/";

    /** Our texture path (inside assets/echodiving/) -> how to build it. */
    private static final Map<String, Recipe> RECIPES = new LinkedHashMap<>();

    static {
        RECIPES.put("textures/block/echo_backtank.png", new Recipe("block/netherite_backtank.png", img -> {}));
        RECIPES.put("textures/item/echo_diving_helmet.png", new Recipe("item/netherite_diving_helmet.png", img -> {}));
        RECIPES.put("textures/item/echo_diving_boots.png", new Recipe("item/netherite_diving_boots.png", img -> {}));
        RECIPES.put("textures/models/armor/echo_diving_layer_1.png", new Recipe("models/armor/netherite_diving_layer_1.png", EchoTextures::glassVisor));
        RECIPES.put("textures/models/armor/echo_diving_layer_2.png", new Recipe("models/armor/netherite_diving_layer_2.png", img -> {}));
        RECIPES.put("textures/models/armor/echo_diving_arm.png", new Recipe("models/armor/netherite_diving_arm.png", img -> {}));
    }

    private static Map<String, byte[]> cache;

    private EchoTextures() {}

    public static Iterable<String> paths() {
        return RECIPES.keySet();
    }

    /** PNG bytes for one of our texture paths, or null if it could not be built. */
    public static synchronized byte[] get(String path) {
        if (cache == null) {
            cache = buildAll();
        }
        return cache.get(path);
    }

    private static Map<String, byte[]> buildAll() {
        long start = System.nanoTime();
        Map<String, byte[]> out = new LinkedHashMap<>();
        IModFileInfo create = ModList.get().getModFileById("create");
        if (create == null) {
            LOGGER.error("Echo Diving Gear: Create is not loaded, the echo diving textures cannot be built");
            return out;
        }
        for (Map.Entry<String, Recipe> entry : RECIPES.entrySet()) {
            Recipe recipe = entry.getValue();
            Path source = create.getFile().findResource(CREATE + recipe.source());
            try (InputStream in = Files.newInputStream(source);
                 NativeImage img = NativeImage.read(NativeImage.Format.RGBA, in)) {
                recolor(img, entry.getKey().endsWith("echo_diving_boots.png"));
                recipe.details().accept(img);
                out.put(entry.getKey(), img.asByteArray());
            } catch (IOException | RuntimeException e) {
                LOGGER.error("Echo Diving Gear: could not build {} from Create's {}", entry.getKey(), recipe.source(), e);
            }
        }
        LOGGER.info("Echo Diving Gear: built {} echo textures from Create's netherite diving gear in {} ms",
                out.size(), (System.nanoTime() - start) / 1_000_000);
        return out;
    }

    // ---------------------------------------------------------------- palette swap

    /** Netherite greys, by brightness, to dark sculk teal. {brightness, r, g, b} */
    private static final int[][] NEUTRAL = {
            {0, 3, 8, 11}, {17, 6, 16, 20}, {30, 8, 26, 31}, {42, 11, 37, 43}, {55, 14, 50, 57}, {68, 17, 64, 72},
            {82, 22, 80, 89}, {98, 30, 98, 107}, {120, 48, 122, 128}, {145, 84, 156, 160}, {170, 128, 192, 195}, {255, 232, 255, 255}};
    /** Netherite's red and orange details, by brightness, to glowing cyan. */
    private static final int[][] GLOW = {
            {0, 0, 40, 50}, {50, 0, 92, 106}, {70, 0, 128, 140}, {85, 12, 165, 180}, {110, 41, 212, 235},
            {160, 80, 232, 245}, {200, 165, 250, 255}, {255, 235, 255, 255}};

    private static void recolor(NativeImage img, boolean boots) {
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int abgr = img.getPixelRGBA(x, y);
                int a = abgr >>> 24;
                if (a == 0) {
                    continue;
                }
                int r = abgr & 0xFF, g = (abgr >> 8) & 0xFF, b = (abgr >> 16) & 0xFF;
                int[] rgb;
                if (boots && r == 101 && g == 97 && b == 86) {
                    rgb = new int[] {80, 232, 245};        // glowing buckle
                } else if (boots && r == 73 && g == 66 && b == 53) {
                    rgb = new int[] {12, 165, 180};        // buckle shade
                } else {
                    rgb = ramp(isWarm(r, g, b) ? GLOW : NEUTRAL, 0.299 * r + 0.587 * g + 0.114 * b);
                }
                img.setPixelRGBA(x, y, pack(rgb[0], rgb[1], rgb[2], a));
            }
        }
    }

    /** Reds, oranges and yellows: the parts of netherite gear that glow. */
    private static boolean isWarm(int r, int g, int b) {
        int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        if (max - min <= 40) {
            return false;
        }
        double mx = max / 255.0, mn = min / 255.0, d = mx - mn, l = (mx + mn) / 2;
        double s = l <= 0.5 ? d / (mx + mn) : d / (2 - mx - mn);
        double h;
        if (max == r) {
            h = ((g - b) / 255.0 / d) / 6;
        } else if (max == g) {
            h = (2 + (b - r) / 255.0 / d) / 6;
        } else {
            h = (4 + (r - g) / 255.0 / d) / 6;
        }
        if (h < 0) {
            h += 1;
        }
        return s > 0.35 && (h < 0.17 || h > 0.9);
    }

    private static int[] ramp(int[][] stops, double brightness) {
        for (int i = 1; i < stops.length; i++) {
            int[] lo = stops[i - 1], hi = stops[i];
            if (brightness <= hi[0]) {
                double t = (brightness - lo[0]) / (hi[0] - lo[0]);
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
     * Replaces the flat orange visor slit with a cyan glass window at eye level, so the wearer's face shows through.
     * The glass is mostly clear (cyan and skin tones would turn grey), with a cyan top edge and a small reflection.
     * Rendered as translucent by HumanoidArmorLayerMixin.
     */
    private static void glassVisor(NativeImage img) {
        if (img.getWidth() != 64 || img.getHeight() != 32) {
            return; // unexpected layout: keep the plain recolor
        }
        for (int y = 10; y <= 12; y++) {
            int light = y == 11 ? pack(28, 196, 218, 255) : pack(0, 104, 120, 255);
            img.setPixelRGBA(8, y, light);
            img.setPixelRGBA(15, y, light);
            for (int x = 9; x <= 14; x++) {
                img.setPixelRGBA(x, y, y == 10 ? pack(40, 220, 240, 95) : pack(40, 220, 240, 28));
            }
        }
        img.setPixelRGBA(9, 10, pack(225, 255, 255, 150));
        img.setPixelRGBA(10, 10, pack(225, 255, 255, 150));
        img.setPixelRGBA(9, 11, pack(225, 255, 255, 70));
    }

    /** The full id of the suit texture, used to render it translucent. */
    public static final net.minecraft.resources.ResourceLocation SUIT_TEXTURE = EchoDiving.id("textures/models/armor/echo_diving_layer_1.png");

    private record Recipe(String source, Consumer<NativeImage> details) {}
}
