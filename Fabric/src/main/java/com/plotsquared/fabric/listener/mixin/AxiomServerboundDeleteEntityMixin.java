package com.plotsquared.fabric.listener.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.axiom.packets.AxiomServerboundDeleteEntity;
import com.plotsquared.fabric.FabricPlatform;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;

@Mixin(AxiomServerboundDeleteEntity.class)
public class AxiomServerboundDeleteEntityMixin {

    /**
     * Axiom skips entities it can't find, so hide the ones in plots the player can't build in.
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

}
