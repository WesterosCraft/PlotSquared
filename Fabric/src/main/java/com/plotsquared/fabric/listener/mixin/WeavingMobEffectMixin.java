package com.plotsquared.fabric.listener.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.plotsquared.fabric.listener.event.WeavingCobwebCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.world.effect.WeavingMobEffect")
public class WeavingMobEffectMixin {

    @WrapOperation(
            method = "spawnCobwebsRandomlyAround",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
            )
    )
    private boolean onPlaceCobweb(Level level, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
        if (WeavingCobwebCallback.EVENT.invoker().onCobwebPlace(level, pos) == InteractionResult.FAIL) {
            return false;
        }
        return original.call(level, pos, state, flags);
    }

}
