package io.github.santiyami.echodiving.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.santiyami.echodiving.EchoDiving;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Create draws its layered backtanks with its own renderer, which skips the vanilla armor trim pass, so a trimmed
 * Echo Backtank showed no trim. This layer draws that missing trim on the body and arms, the same way vanilla
 * draws a chestplate trim. Same approach as Create: Backtank Trims uses for the netherite backtank.
 */
public class EchoBacktankTrimLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private final HumanoidModel<T> trimModel;

    public EchoBacktankTrimLayer(RenderLayerParent<T, M> parent, HumanoidModel<T> trimModel) {
        super(parent);
        this.trimModel = trimModel;
    }

    /** Adds the layer to players and every other humanoid renderer (zombies, skeletons, armor stands...). */
    public static void addToRenderers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            add(event.getSkin(skin), event);
        }
        for (EntityType<?> type : event.getEntityTypes()) {
            add(event.getRenderer(type), event);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void add(EntityRenderer<?> renderer, EntityRenderersEvent.AddLayers event) {
        if (renderer instanceof LivingEntityRenderer living && living.getModel() instanceof HumanoidModel) {
            HumanoidModel model = new HumanoidModel<>(event.getEntityModels().bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
            living.addLayer(new EchoBacktankTrimLayer(living, model));
        }
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, T entity, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.getPose() == Pose.SLEEPING) {
            return;
        }
        ItemStack stack = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!stack.is(EchoDiving.ECHO_BACKTANK) || !(stack.getItem() instanceof ArmorItem armor)) {
            return;
        }
        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim == null || !(getParentModel() instanceof HumanoidModel<?> parent)) {
            return;
        }
        copyPose(parent, trimModel);
        trimModel.setAllVisible(false);
        trimModel.body.visible = true;
        trimModel.rightArm.visible = true;
        trimModel.leftArm.visible = true;

        TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager()
                .getAtlas(Sheets.ARMOR_TRIMS_SHEET).getSprite(trim.outerTexture(armor.getMaterial()));
        trimModel.renderToBuffer(poseStack,
                sprite.wrap(buffers.getBuffer(Sheets.armorTrimsSheet(trim.pattern().value().decal()))),
                light, OverlayTexture.NO_OVERLAY);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void copyPose(HumanoidModel<?> from, HumanoidModel to) {
        from.copyPropertiesTo(to);
    }
}
