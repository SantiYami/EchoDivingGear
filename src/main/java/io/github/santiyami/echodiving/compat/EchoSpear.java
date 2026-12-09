package io.github.santiyami.echodiving.compat;

import com.blackgear.vanillabackport.common.level.items.spear.SpearItem;
import create_deep_dark.configuration.ConfigConfiguration;
import create_deep_dark.init.CreateDeepDarkModItems;
import io.github.santiyami.echodiving.EchoDiving;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Echo Spear: VanillaBackport's netherite spear upgraded with the Echo Ingot.
 * This class touches VanillaBackport's classes, so it is only loaded when VanillaBackport is installed.
 */
public final class EchoSpear {
    /** Effects last 5 seconds, like the Echo Sword's. */
    private static final int EFFECT_TICKS = 100;

    /**
     * Netherite's damage and mining stats (so the spear hits like the netherite spear, as the Echo Sword hits like
     * the netherite sword), with the Echo Sword's durability and enchantability, repaired with Echo Ingots.
     */
    private static final Tier ECHO_TIER = new Tier() {
        @Override
        public int getUses() {
            return 2124;
        }

        @Override
        public float getSpeed() {
            return Tiers.NETHERITE.getSpeed();
        }

        @Override
        public float getAttackDamageBonus() {
            return Tiers.NETHERITE.getAttackDamageBonus();
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return Tiers.NETHERITE.getIncorrectBlocksForDrops();
        }

        @Override
        public int getEnchantmentValue() {
            return 16;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(CreateDeepDarkModItems.ECHO_INGOT.get());
        }
    };

    private EchoSpear() {}

    public static DeferredItem<Item> register(DeferredRegister.Items items) {
        // Same charge, reach and timing values as VanillaBackport's netherite spear.
        return items.register("echo_spear", () -> new SpearItem(ECHO_TIER, 1.15F, 1.2F, 0.4F, 2.5F, 7.0F, 5.5F, 5.1F, 8.75F, 4.6F,
                new Item.Properties().fireResistant()));
    }

    /**
     * Like the Echo Sword: a hit from someone holding the Echo Spear inflicts Weakness and Darkness for 5 seconds,
     * level II when Deep Dark's "strong sword" option is on and level I when it is off.
     */
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()
                || !(event.getSource().getEntity() instanceof LivingEntity attacker)
                || event.getSource().getDirectEntity() != attacker
                || !attacker.getMainHandItem().is(EchoDiving.ECHO_SPEAR.get())) {
            return;
        }
        int amplifier = ConfigConfiguration.STRONG_SWORD.get() ? 1 : 0;
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, EFFECT_TICKS, amplifier), attacker);
        target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, EFFECT_TICKS, amplifier), attacker);
    }
}
