package com.plotsquared.fabric.listener;

import net.minecraft.server.level.ServerPlayer;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * The player whose Axiom "tick blocks" request is being handled. Axiom's block updater doesn't know the player, so
 * the packet mixin stores it here for the updater mixin. Only used on the server thread.
 */
public final class AxiomTickContext {

    public static @Nullable ServerPlayer player;

    private AxiomTickContext() {
    }

}
