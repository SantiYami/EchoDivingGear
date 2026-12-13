package io.github.santiyami.echodiving.mixin;

import io.github.santiyami.echodiving.EchoDiving;
import io.github.santiyami.echodiving.client.EchoDivingClient;
import io.github.santiyami.echodiving.client.SodiumSpriteActivator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Draws the Echo Spear with its long model when held or worn, and with the flat icon in GUIs, item frames and on the
 * ground, the same way VanillaBackport does for its own spears (and vanilla for the trident).
 */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
    private BakedModel echodiving$spearInHand(BakedModel model, ItemStack stack, ItemDisplayContext context) {
        if (EchoDiving.ECHO_SPEAR == null || !stack.is(EchoDiving.ECHO_SPEAR)) {
            return model;
        }
        if (stack.hasFoil()) {
            SodiumSpriteActivator.markSpearActive();
        }
        if (context == ItemDisplayContext.GUI || context == ItemDisplayContext.FIXED || context == ItemDisplayContext.GROUND) {
            return model;
        }
        return Minecraft.getInstance().getModelManager().getModel(EchoDivingClient.SPEAR_IN_HAND);
    }
}
