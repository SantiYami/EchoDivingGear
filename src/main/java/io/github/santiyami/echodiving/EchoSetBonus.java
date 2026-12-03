package io.github.santiyami.echodiving;

import create_deep_dark.configuration.ConfigConfiguration;
import create_deep_dark.init.CreateDeepDarkModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Create: Deep Dark gives Resistance and Strength to anyone wearing the full Echo armor, but it only checks its own
 * four pieces. This handler gives the same bonus when Echo diving pieces replace them, following the same rule as
 * Create's netherite diving set: diving helmet, backtank and diving boots, plus regular Echo leggings.
 * Sets made only of Deep Dark's pieces are left to Deep Dark.
 */
public final class EchoSetBonus {
    /** Effects last 3 seconds and are refreshed every second, so they never run out while the set is worn. */
    private static final int EFFECT_DURATION = 60;
    private static final int CHECK_INTERVAL = 20;

    private EchoSetBonus() {}

    public static void onEntityTick(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof LivingEntity entity) || entity.level().isClientSide()) {
            return;
        }
        if (entity.tickCount % CHECK_INTERVAL != 0 || !wearsFullEchoSetWithDivingGear(entity)) {
            return;
        }
        int amplifier = amplifier();
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, EFFECT_DURATION, amplifier, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, EFFECT_DURATION, amplifier, false, false));
    }

    public static boolean wearsFullEchoSetWithDivingGear(LivingEntity entity) {
        ItemStack head = entity.getItemBySlot(EquipmentSlot.HEAD);
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack legs = entity.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);

        boolean diving = head.is(EchoDiving.ECHO_DIVING_HELMET) || chest.is(EchoDiving.ECHO_BACKTANK) || feet.is(EchoDiving.ECHO_DIVING_BOOTS);
        return diving
                && isEither(head, EchoDiving.ECHO_DIVING_HELMET.get(), CreateDeepDarkModItems.ECHO_ARMOR_HELMET.get())
                && isEither(chest, EchoDiving.ECHO_BACKTANK.get(), CreateDeepDarkModItems.ECHO_ARMOR_CHESTPLATE.get())
                && legs.is(CreateDeepDarkModItems.ECHO_ARMOR_LEGGINGS.get())
                && isEither(feet, EchoDiving.ECHO_DIVING_BOOTS.get(), CreateDeepDarkModItems.ECHO_ARMOR_BOOTS.get());
    }

    private static boolean isEither(ItemStack stack, Item a, Item b) {
        return stack.is(a) || stack.is(b);
    }

    /** Deep Dark's "strong_armor" option: level II effects (amplifier 1) when true, its default; level I when false. */
    public static int amplifier() {
        try {
            return ConfigConfiguration.STRONG_ARMOR.get() ? 1 : 0;
        } catch (IllegalStateException notLoadedYet) {
            return 1;
        }
    }
}
