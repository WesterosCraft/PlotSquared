package com.plotsquared.fabric.listener.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.axiom.AxiomServer;
import com.moulberry.axiom.packets.AxiomServerboundSpawnEntity;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.plotsquared.fabric.FabricPlatform;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AxiomServerboundSpawnEntity.class)
public class AxiomServerboundSpawnEntityMixin {


    @WrapMethod(method = "handle")
    public void onHandle(MinecraftServer server, ServerPlayer player, Operation<Void> original){
        if(AxiomServer.hasPermission(player, AxiomPermission.ENTITY)) {
            original.call(server, player);
        }
    }

    /**
     * Checks where the entity really ends up, because its position can come from its data instead of the packet.
     */
    @WrapOperation(
            method = "handle",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;tryAddFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)Z"
            )
    )
    private boolean plotsquared$checkSpawnPosition(
            ServerLevel level, Entity entity, Operation<Boolean> original, MinecraftServer server, ServerPlayer player
    ) {
        boolean allowed = entity.getSelfAndPassengers().allMatch(
                e -> FabricPlatform.PLATFORM.blockEventListener.canEditAxiom(player, level, e.blockPosition()));
        return allowed && original.call(level, entity);
    }

}
