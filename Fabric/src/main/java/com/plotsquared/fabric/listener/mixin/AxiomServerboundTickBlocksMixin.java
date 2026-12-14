package com.plotsquared.fabric.listener.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.axiom.packets.AxiomServerboundTickBlocks;
import com.plotsquared.fabric.listener.AxiomTickContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(AxiomServerboundTickBlocks.class)
public class AxiomServerboundTickBlocksMixin {

    @WrapMethod(method = "handle")
    private void plotsquared$rememberPlayer(MinecraftServer server, ServerPlayer player, Operation<Void> original) {
        AxiomTickContext.player = player;
        try {
            original.call(server, player);
        } finally {
            AxiomTickContext.player = null;
        }
    }

}
