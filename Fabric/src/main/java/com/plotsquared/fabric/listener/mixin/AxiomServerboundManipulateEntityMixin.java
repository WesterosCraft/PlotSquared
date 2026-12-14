package com.plotsquared.fabric.listener.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.axiom.packets.AxiomServerboundManipulateEntity;
import com.plotsquared.fabric.FabricPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;

/**
 * The player must be allowed to build both where the entity is and where it ends up.
 */
@Mixin(AxiomServerboundManipulateEntity.class)
public class AxiomServerboundManipulateEntityMixin {

    /**
     * Axiom skips entities (and passengers) it can't find, so hide the ones in plots the player can't build in.
     */
    @WrapOperation(
            method = "handle",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getEntity(Ljava/util/UUID;)Lnet/minecraft/world/entity/Entity;"
            )
    )
    private Entity plotsquared$hideDeniedEntities(
            ServerLevel level, UUID uuid, Operation<Entity> original, MinecraftServer server, ServerPlayer player
    ) {
        Entity entity = original.call(level, uuid);
        if (entity == null || FabricPlatform.PLATFORM.blockEventListener.canEditAxiom(player, level, entity.blockPosition())) {
            return entity;
        }
        return null;
    }

    @WrapOperation(
            method = "handle",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setPos(DDD)V")
    )
    private void plotsquared$checkDestination(
            Entity entity, double x, double y, double z, Operation<Void> original, MinecraftServer server, ServerPlayer player
    ) {
        if (FabricPlatform.PLATFORM.blockEventListener.canEditAxiom(
                player, player.serverLevel(), BlockPos.containing(x, y, z))) {
            original.call(entity, x, y, z);
        }
    }

    /**
     * Entity data can hold a position too. If it moves the entity somewhere the player can't build, undo the change.
     */
    @WrapOperation(
            method = "handle",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/moulberry/axiom/utils/EntityDataUtils;load(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/nbt/CompoundTag;)V"
            )
    )
    private void plotsquared$checkDataPosition(
            Entity entity, CompoundTag data, Operation<Void> original, MinecraftServer server, ServerPlayer player
    ) {
        CompoundTag before = entity.saveWithoutId(new CompoundTag());
        original.call(entity, data);
        if (!FabricPlatform.PLATFORM.blockEventListener.canEditAxiom(player, player.serverLevel(), entity.blockPosition())) {
            original.call(entity, before);
        }
    }

}
