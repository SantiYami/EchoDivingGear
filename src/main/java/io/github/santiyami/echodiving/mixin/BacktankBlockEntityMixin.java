package io.github.santiyami.echodiving.mixin;

import com.simibubi.create.content.equipment.armor.BacktankBlockEntity;
import io.github.santiyami.echodiving.EchoDiving;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Create names a placed backtank "Netherite Backtank" or else "Copper Backtank"; the Echo Backtank keeps its own name. */
@Mixin(value = BacktankBlockEntity.class, remap = false)
public abstract class BacktankBlockEntityMixin {
    @Inject(method = "getDefaultName", at = @At("HEAD"), cancellable = true, require = 0)
    private static void echodiving$echoName(BlockState state, CallbackInfoReturnable<Component> cir) {
        if (state.is(EchoDiving.ECHO_BACKTANK_BLOCK)) {
            cir.setReturnValue(EchoDiving.ECHO_BACKTANK.get().getDescription());
        }
    }
}
