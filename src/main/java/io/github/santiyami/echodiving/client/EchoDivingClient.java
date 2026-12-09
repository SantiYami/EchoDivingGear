package io.github.santiyami.echodiving.client;

import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import io.github.santiyami.echodiving.EchoDiving;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.List;

public final class EchoDivingClient {
    /** Partial models for the placed Echo Backtank, swapped in by BacktankRendererMixin. */
    public static final PartialModel BACKTANK_COGS = PartialModel.of(EchoDiving.id("block/echo_backtank/block_cogs"));
    public static final PartialModel BACKTANK_SHAFT = PartialModel.of(EchoDiving.id("block/echo_backtank/block_shaft_input"));

    /** The Echo Spear's long held model, used everywhere except in GUIs, item frames and on the ground (see ItemRendererMixin). */
    public static final ModelResourceLocation SPEAR_IN_HAND = ModelResourceLocation.standalone(EchoDiving.id("item/echo_spear_in_hand"));

    private static final ResourceLocation ARM_TEXTURE = EchoDiving.id("textures/models/armor/echo_diving_arm.png");
    private static boolean wearingEchoBacktank;

    private EchoDivingClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(EchoDivingClient::clientSetup);
        modBus.addListener(EchoTexturePack::register);
        modBus.addListener(EchoDivingClient::registerModels);
        modBus.addListener(EntityRenderersEvent.AddLayers.class, EchoBacktankTrimLayer::addToRenderers);
        NeoForge.EVENT_BUS.addListener(EchoDivingClient::clientTick);
        NeoForge.EVENT_BUS.addListener(EchoDivingClient::renderArm);
    }

    /** Create-style tooltips (hold Shift) from the item.echodiving.*.tooltip.* lang keys. */
    private static void clientSetup(FMLClientSetupEvent event) {
        List<Item> items = new ArrayList<>(List.of(EchoDiving.ECHO_DIVING_HELMET.get(), EchoDiving.ECHO_BACKTANK.get(), EchoDiving.ECHO_DIVING_BOOTS.get()));
        if (EchoDiving.ECHO_SPEAR != null) {
            items.add(EchoDiving.ECHO_SPEAR.get());
        }
        for (Item item : items) {
            TooltipModifier.REGISTRY.register(item, new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE));
        }
    }

    private static void registerModels(ModelEvent.RegisterAdditional event) {
        if (EchoDiving.ECHO_SPEAR != null) {
            event.register(SPEAR_IN_HAND);
        }
    }

    private static void clientTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        wearingEchoBacktank = player != null && player.getItemBySlot(EquipmentSlot.CHEST).is(EchoDiving.ECHO_BACKTANK);
    }

    /** First-person sleeve, like Create draws for the netherite backtank. */
    private static void renderArm(RenderArmEvent event) {
        if (!wearingEchoBacktank) {
            return;
        }
        AbstractClientPlayer player = event.getPlayer();
        if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) {
            return;
        }
        PlayerModel<AbstractClientPlayer> model = renderer.getModel();
        model.attackTime = 0;
        model.crouching = false;
        model.swimAmount = 0;
        model.setupAnim(player, 0, 0, 0, 0, 0);

        ModelPart sleeve = event.getArm() == HumanoidArm.LEFT ? model.leftSleeve : model.rightSleeve;
        sleeve.xRot = 0;
        sleeve.render(event.getPoseStack(), event.getMultiBufferSource().getBuffer(RenderType.entitySolid(ARM_TEXTURE)),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        event.setCanceled(true);
    }
}
