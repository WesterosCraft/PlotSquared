package com.plotsquared.fabric.listener.mixin;

import com.moulberry.axiom.packets.AxiomServerboundSetBlock;
import com.plotsquared.fabric.FabricPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(AxiomServerboundSetBlock.class)
public class AxiomServerboundSetBlockPacketMixin {

    @Shadow
    @Final
    private Map<BlockPos, BlockState> blocks;

    /**
     * Drops the blocks the player may not place. This runs after Axiom has checked its own permission and dropped
     * unloaded positions, so one packet can't reach other plots through symmetry or similar tools.
     */
    @Inject(
            method = "handle",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;isEmpty()Z", ordinal = 0, remap = false)
    )
    private void plotsquared$removeDeniedBlocks(MinecraftServer server, ServerPlayer player, CallbackInfo ci) {
        ServerLevel level = player.serverLevel();
        this.blocks.entrySet().removeIf(entry -> {
            InteractionResult result = FabricPlatform.PLATFORM.blockEventListener.blockCreateAxiom(
                    player, level, entry.getKey(), entry.getValue(), null
            );
            if (result == InteractionResult.PASS) {
                return false;
            }
            // The client already shows the block, so send back what is really there
            player.connection.send(new ClientboundBlockUpdatePacket(level, entry.getKey()));
            return true;
        });
    }

}
