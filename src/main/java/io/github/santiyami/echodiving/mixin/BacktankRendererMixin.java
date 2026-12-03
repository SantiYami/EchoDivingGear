package io.github.santiyami.echodiving.mixin;

import com.simibubi.create.content.equipment.armor.BacktankRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import io.github.santiyami.echodiving.EchoDiving;
import io.github.santiyami.echodiving.client.EchoDivingClient;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Create picks the cog and shaft models for a backtank with "netherite or else copper". These are used by the placed
 * backtank, its Flywheel visual and the backtank drawn on the player's back, so the Echo Backtank needs its own here.
 */
@Mixin(value = BacktankRenderer.class, remap = false)
public abstract class BacktankRendererMixin {
    @Inject(method = "getCogsModel", at = @At("HEAD"), cancellable = true, require = 0)
    private static void echodiving$echoCogs(BlockState state, CallbackInfoReturnable<PartialModel> cir) {
        if (state.is(EchoDiving.ECHO_BACKTANK_BLOCK)) {
            cir.setReturnValue(EchoDivingClient.BACKTANK_COGS);
        }
    }

    @Inject(method = "getShaftModel", at = @At("HEAD"), cancellable = true, require = 0)
    private static void echodiving$echoShaft(BlockState state, CallbackInfoReturnable<PartialModel> cir) {
        if (state.is(EchoDiving.ECHO_BACKTANK_BLOCK)) {
            cir.setReturnValue(EchoDivingClient.BACKTANK_SHAFT);
        }
    }
}
