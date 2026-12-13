package io.github.santiyami.echodiving.client;

import io.github.santiyami.echodiving.EchoDiving;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.fml.ModList;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.Function;

/**
 * Keeps the Echo Spear's animated textures running when the spear is enchanted and Sodium is installed.
 * With Sodium's "Animate only visible textures" option, a texture only animates in frames where Sodium sees it drawn.
 * Sodium notices that only when an item is drawn straight into a buffer; the enchantment glint draws the item
 * through a combined buffer instead, so an enchanted spear's textures stop animating.
 * This marks them as drawn whenever an enchanted spear is rendered.
 * Sodium is reached through reflection, so this mod needs no Sodium jar to build or run.
 */
public final class SodiumSpriteActivator {
    private static final MethodHandle MARK_ACTIVE = find();

    private SodiumSpriteActivator() {}

    public static void markSpearActive() {
        if (MARK_ACTIVE == null) {
            return;
        }
        Function<net.minecraft.resources.ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        mark(atlas.apply(EchoDiving.id("item/echo_spear")));
        mark(atlas.apply(EchoDiving.id("item/echo_spear_in_hand")));
    }

    private static void mark(TextureAtlasSprite sprite) {
        try {
            MARK_ACTIVE.invoke(sprite);
        } catch (Throwable ignored) {
            // Sodium changed its API: the spear only loses its animation while enchanted, as without this class.
        }
    }

    private static MethodHandle find() {
        if (!ModList.get().isLoaded("sodium")) {
            return null;
        }
        try {
            Class<?> api = Class.forName("net.caffeinemc.mods.sodium.api.texture.SpriteUtil");
            Object instance = api.getField("INSTANCE").get(null);
            return MethodHandles.publicLookup()
                    .findVirtual(api, "markSpriteActive", MethodType.methodType(void.class, TextureAtlasSprite.class))
                    .bindTo(instance);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}
