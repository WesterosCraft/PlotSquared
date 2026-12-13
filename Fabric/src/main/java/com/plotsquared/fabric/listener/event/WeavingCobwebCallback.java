package com.plotsquared.fabric.listener.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;

/**
 * Fired for every cobweb the weaving effect wants to place when an affected entity dies.
 */
public interface WeavingCobwebCallback {

    Event<WeavingCobwebCallback> EVENT = EventFactory.createArrayBacked(
            WeavingCobwebCallback.class,
            callbacks -> (level, pos) -> {
                for (WeavingCobwebCallback callback : callbacks) {
                    InteractionResult result = callback.onCobwebPlace(level, pos);
                    if (result != InteractionResult.PASS) {
                        return result;
                    }
                }
                return InteractionResult.PASS;
            }
    );

    InteractionResult onCobwebPlace(Level level, BlockPos pos);

}
