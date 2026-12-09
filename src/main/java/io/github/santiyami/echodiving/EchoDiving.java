package io.github.santiyami.echodiving;

import com.mojang.logging.LogUtils;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.equipment.armor.BacktankBlock;
import com.simibubi.create.content.equipment.armor.BacktankItem;
import com.simibubi.create.content.equipment.armor.DivingBootsItem;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;
import io.github.santiyami.echodiving.client.EchoDivingClient;
import io.github.santiyami.echodiving.compat.EchoSpear;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Echo Diving Gear: Create's diving helmet, backtank and boots upgraded with Create: Deep Dark's Echo Ingot.
 * The items reuse Create's own classes, so every diving behaviour works as it does for netherite, and they use
 * Deep Dark's echo armor material, so they get the same stats as the rest of the Echo armor.
 */
@Mod(EchoDiving.MOD_ID)
public class EchoDiving {
    public static final String MOD_ID = "echodiving";
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Create: Deep Dark's echo armor material, resolved lazily from its registry. */
    public static final Holder<ArmorMaterial> ECHO_MATERIAL =
            DeferredHolder.create(Registries.ARMOR_MATERIAL, ResourceLocation.fromNamespaceAndPath("create_deep_dark", "echo_armor"));
    /** Same durability multiplier as Deep Dark's Echo armor. */
    private static final int DURABILITY_MULTIPLIER = 39;
    /** Same stress impact as Create's backtanks. */
    private static final double BACKTANK_STRESS_IMPACT = 4.0;
    /** Armor textures: textures/models/armor/echo_diving_layer_1.png and _layer_2.png */
    private static final ResourceLocation ARMOR_TEXTURE = id("echo_diving");
    private static final ResourceKey<CreativeModeTab> DEEP_DARK_TAB =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("create_deep_dark", "create_deep_dark"));

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredBlock<BacktankBlock> ECHO_BACKTANK_BLOCK = BLOCKS.register("echo_backtank",
            () -> new BacktankBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK)));

    public static final DeferredItem<DivingHelmetItem> ECHO_DIVING_HELMET = ITEMS.register("echo_diving_helmet",
            () -> new DivingHelmetItem(ECHO_MATERIAL, new Item.Properties().fireResistant()
                    .durability(ArmorItem.Type.HELMET.getDurability(DURABILITY_MULTIPLIER)), ARMOR_TEXTURE));

    public static final DeferredItem<BacktankItem.Layered> ECHO_BACKTANK = ITEMS.register("echo_backtank",
            () -> new BacktankItem.Layered(ECHO_MATERIAL, new Item.Properties().fireResistant(), ARMOR_TEXTURE,
                    EchoDiving.ECHO_BACKTANK_PLACEABLE::get));

    /** The item form used to place the backtank as a block, like Create's netherite_backtank_placeable. */
    public static final DeferredItem<BacktankItem.BacktankBlockItem> ECHO_BACKTANK_PLACEABLE = ITEMS.register("echo_backtank_placeable",
            () -> new BacktankItem.BacktankBlockItem(ECHO_BACKTANK_BLOCK.get(), () -> ECHO_BACKTANK.get(), new Item.Properties()));

    public static final DeferredItem<DivingBootsItem> ECHO_DIVING_BOOTS = ITEMS.register("echo_diving_boots",
            () -> new DivingBootsItem(ECHO_MATERIAL, new Item.Properties().fireResistant()
                    .durability(ArmorItem.Type.BOOTS.getDurability(DURABILITY_MULTIPLIER)), ARMOR_TEXTURE));

    /**
     * The Echo Spear, only registered when VanillaBackport (which backports the spears) is installed; null otherwise.
     * Typed as a plain Item so this class never loads VanillaBackport's classes.
     */
    @Nullable
    public static DeferredItem<Item> ECHO_SPEAR;

    public EchoDiving(IEventBus modBus) {
        if (ModList.get().isLoaded("vanillabackport")) {
            ECHO_SPEAR = EchoSpear.register(ITEMS);
            NeoForge.EVENT_BUS.addListener(EchoSpear::onIncomingDamage);
        }
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(EchoDiving::addToBacktankBlockEntity);
        modBus.addListener(EchoDiving::commonSetup);
        modBus.addListener(EchoDiving::addToCreativeTabs);
        NeoForge.EVENT_BUS.addListener(EchoSetBonus::onEntityTick);
        if (FMLEnvironment.dist.isClient()) {
            EchoDivingClient.init(modBus);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    /** The placed Echo Backtank uses Create's own backtank block entity, renderer and visual. */
    private static void addToBacktankBlockEntity(BlockEntityTypeAddBlocksEvent event) {
        event.modify(AllBlockEntityTypes.BACKTANK.get(), ECHO_BACKTANK_BLOCK.get());
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        BlockStressValues.IMPACTS.register(ECHO_BACKTANK_BLOCK.get(), () -> BACKTANK_STRESS_IMPACT);
        LOGGER.info("Echo Diving Gear loaded: echo diving helmet, backtank and boots registered{}",
                ECHO_SPEAR != null ? ", plus the echo spear (VanillaBackport found)" : "");
    }

    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT || event.getTabKey().equals(DEEP_DARK_TAB)) {
            event.accept(ECHO_DIVING_HELMET.get());
            // Full of air, like Create's own backtanks in its creative tab. Crafted ones keep the air of the
            // netherite backtank they were upgraded from.
            ItemStack fullTank = new ItemStack(ECHO_BACKTANK.get());
            fullTank.set(AllDataComponents.BACKTANK_AIR, BacktankUtil.maxAirWithoutEnchants());
            event.accept(fullTank);
            event.accept(ECHO_DIVING_BOOTS.get());
            if (ECHO_SPEAR != null) {
                event.accept(ECHO_SPEAR.get());
            }
        }
    }
}
