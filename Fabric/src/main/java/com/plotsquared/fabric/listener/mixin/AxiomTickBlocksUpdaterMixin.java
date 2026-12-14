package com.plotsquared.fabric.listener.mixin;

import com.plotsquared.fabric.FabricPlatform;
import com.plotsquared.fabric.listener.AxiomTickContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Axiom's "tick blocks" updates block shapes and fluids in a selection, so it may only touch blocks the player can change.
 */
@Mixin(targets = "com.moulberry.axiom.packets.AxiomServerboundTickBlocks$Updater")
public class AxiomTickBlocksUpdaterMixin {

    @Inject(method = "accept(III)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void plotsquared$skipDeniedBlocks(int x, int y, int z, CallbackInfo ci) {
        ServerPlayer player = AxiomTickContext.player;
        if (player != null && !FabricPlatform.PLATFORM.blockEventListener.canTickAxiom(
                player, player.serverLevel(), new BlockPos(x, y, z))) {
            ci.cancel();
        }
    }

}
