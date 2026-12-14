package com.plotsquared.fabric.listener.mixin;

import com.moulberry.axiom.packets.AxiomServerboundSetBuffer;
import com.moulberry.axiom.world_modification.BiomeBuffer;
import com.moulberry.axiom.world_modification.BlockBuffer;
import com.moulberry.axiom.world_modification.BlockOrBiomeBuffer;
import com.plotsquared.fabric.FabricPlatform;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Takes the changes a player may not make out of the buffer, then leaves the rest to Axiom. Axiom applies buffers over
 * several ticks, so the check has to happen before it queues them.
 */
@Mixin(AxiomServerboundSetBuffer.class)
public class AxiomServerboundSetBufferPacketMixin {

    @Shadow
    @Final
    private BlockOrBiomeBuffer buffer;

    @Inject(
            method = "handle",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/moulberry/axiom/packets/AxiomServerboundSetBuffer;applyBlockBufferServer(Lcom/moulberry/axiom/world_modification/BlockBuffer;Lnet/minecraft/server/level/ServerLevel;Ljava/util/function/Consumer;Lnet/minecraft/server/level/ServerPlayer;)V"
            )
    )
    private void plotsquared$filterBlocks(MinecraftServer server, ServerPlayer player, CallbackInfo ci) {
        plotsquared$removeDeniedBlocks((BlockBuffer) this.buffer, player.serverLevel(), player);
    }

    @Inject(
            method = "handle",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/moulberry/axiom/packets/AxiomServerboundSetBuffer;applyBiomeBufferServer(Lcom/moulberry/axiom/world_modification/BiomeBuffer;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;)V"
            )
    )
    private void plotsquared$filterBiomes(MinecraftServer server, ServerPlayer player, CallbackInfo ci) {
        plotsquared$removeDeniedBiomes((BiomeBuffer) this.buffer, player.serverLevel(), player);
    }

    @Unique
    private static void plotsquared$removeDeniedBlocks(BlockBuffer buffer, ServerLevel level, ServerPlayer player) {
        for (Long2ObjectMap.Entry<PalettedContainer<BlockState>> entry : buffer.entrySet()) {
            int cy = BlockPos.getY(entry.getLongKey());
            if (cy < level.getMinSection() || cy >= level.getMaxSection()) {
                continue; // Axiom skips these sections
            }
            int minX = BlockPos.getX(entry.getLongKey()) << 4;
            int minY = cy << 4;
            int minZ = BlockPos.getZ(entry.getLongKey()) << 4;
            PalettedContainer<BlockState> container = entry.getValue();
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        BlockState state = container.get(x, y, z);
                        if (state == BlockBuffer.EMPTY_STATE) {
                            continue;
                        }
                        InteractionResult result = FabricPlatform.PLATFORM.blockEventListener.blockCreateAxiom(
                                player, level, new BlockPos(minX + x, minY + y, minZ + z), state, null
                        );
                        if (result != InteractionResult.PASS) {
                            container.set(x, y, z, BlockBuffer.EMPTY_STATE);
                        }
                    }
                }
            }
        }
    }

    @Unique
    private static void plotsquared$removeDeniedBiomes(BiomeBuffer buffer, ServerLevel level, ServerPlayer player) {
        buffer.map.forEachEntry((x, y, z, id) -> {
            // 0 means "leave the biome alone"
            if (id != 0 && !plotsquared$canChangeBiome(level, player, x, y, z)) {
                buffer.map.put(x, y, z, (byte) 0);
            }
        });
    }

    /**
     * Biomes are stored per 4x4x4 cell, which rarely lines up with plot borders. The cell may change if the player may
     * build in any part of it, otherwise they couldn't set the biome along the edge of their own plot.
     */
    @Unique
    private static boolean plotsquared$canChangeBiome(ServerLevel level, ServerPlayer player, int x, int y, int z) {
        for (int sx = 0; sx < 4; sx++) {
            for (int sy = 0; sy < 4; sy++) {
                for (int sz = 0; sz < 4; sz++) {
                    BlockPos pos = new BlockPos(x * 4 + sx, y * 4 + sy, z * 4 + sz);
                    if (FabricPlatform.PLATFORM.blockEventListener.onBiomeChangeAxiom(player, level, pos) == InteractionResult.PASS) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

}
