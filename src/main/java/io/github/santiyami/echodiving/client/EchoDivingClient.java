package io.github.santiyami.echodiving.client;

import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import io.github.santiyami.echodiving.EchoDiving;
import io.github.santiyami.echodiving.EchoSetBonus;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import java.util.List;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class EchoDivingClient {
    /** Partial models for the placed Echo Backtank, swapped in by BacktankRendererMixin. */
    public static final PartialModel BACKTANK_COGS = PartialModel.of(EchoDiving.id("block/echo_backtank/block_cogs"));
    public static final PartialModel BACKTANK_SHAFT = PartialModel.of(EchoDiving.id("block/echo_backtank/block_shaft_input"));

    private static final ResourceLocation ARM_TEXTURE = EchoDiving.id("textures/models/armor/echo_diving_arm.png");
    private static boolean wearingEchoBacktank;

    private EchoDivingClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(EchoDivingClient::clientSetup);
        modBus.addListener(EchoTexturePack::register);
        NeoForge.EVENT_BUS.addListener(EchoDivingClient::clientTick);
        NeoForge.EVENT_BUS.addListener(EchoDivingClient::renderArm);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, EchoDivingClient::fullSetTooltip);
    }

    /** The same "With full set on" lines Deep Dark shows on its Echo armor, right under the item name. */
    private static void fullSetTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(EchoDiving.ECHO_DIVING_HELMET) && !stack.is(EchoDiving.ECHO_BACKTANK) && !stack.is(EchoDiving.ECHO_DIVING_BOOTS)) {
            return;
        }
        int amplifier = EchoSetBonus.amplifier();
        List<Component> tooltip = event.getToolTip();
        tooltip.addAll(Math.min(1, tooltip.size()), List.of(
                Component.translatable("tooltip.echodiving.full_set").withStyle(ChatFormatting.GRAY),
                effectLine(MobEffects.DAMAGE_RESISTANCE, amplifier),
                effectLine(MobEffects.DAMAGE_BOOST, amplifier)));
    }

    private static Component effectLine(Holder<MobEffect> effect, int amplifier) {
        MutableComponent name = Component.translatable(effect.value().getDescriptionId());
        if (amplifier > 0) {
            name.append(" ").append(Component.translatable("potion.potency." + amplifier));
        }
        return Component.literal("- ").withStyle(ChatFormatting.GRAY)
                .append(name.withStyle(ChatFormatting.GREEN))
                .append(Component.literal(" ").append(Component.translatable("tooltip.echodiving.infinite")).withStyle(ChatFormatting.GRAY));
    }

    /** Create-style tooltips (hold Shift) from the item.echodiving.*.tooltip.* lang keys. */
    private static void clientSetup(FMLClientSetupEvent event) {
        for (Item item : new Item[] {EchoDiving.ECHO_DIVING_HELMET.get(), EchoDiving.ECHO_BACKTANK.get(), EchoDiving.ECHO_DIVING_BOOTS.get()}) {
            TooltipModifier.REGISTRY.register(item, new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE));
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
