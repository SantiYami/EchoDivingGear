package io.github.santiyami.echodiving.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.santiyami.echodiving.client.EchoTextures;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Armor is drawn in cutout mode, where every pixel is either solid or invisible. The Echo suit texture is drawn
 * translucent instead, so the helmet's glass visor shows the wearer's face. All its other pixels are fully opaque,
 * so the rest of the suit looks the same. Only this one texture is affected.
 */
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {
    @WrapOperation(
            method = "renderModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/Model;ILnet/minecraft/resources/ResourceLocation;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;armorCutoutNoCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"),
            require = 0)
    private RenderType echodiving$glassVisor(ResourceLocation texture, Operation<RenderType> original) {
        return EchoTextures.SUIT_TEXTURE.equals(texture) ? RenderType.entityTranslucent(texture) : original.call(texture);
    }
}
