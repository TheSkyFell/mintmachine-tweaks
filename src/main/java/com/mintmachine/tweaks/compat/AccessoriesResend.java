package com.mintmachine.tweaks.compat;

import io.wispforest.accessories.impl.AccessoriesEventHandler;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import org.jetbrains.annotations.Nullable;

/**
 * Sends a player their accessory slots again after a death, and once more right before the accessories menu opens.
 * <p>
 * A respawn gives the client a new player with the default slots. Accessories 1.1.0-beta.54 means to send the real ones
 * when the player enters the world, but on NeoForge that check is the wrong way round
 * ({@code AccessoriesEventHandler.entityLoad} asks for a client level and a server player at once), so nothing arrives.
 * With a slot that a mod adds (Dynamic Lantern's), the client then counts fewer slots than the server, and the menu
 * refuses to open until the player joins again.
 */
public final class AccessoriesResend {
    private AccessoriesResend() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (PlayerEvent.PlayerRespawnEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                AccessoriesEventHandler.onTracking(player, player);
            }
        });
    }

    /** The menu shows the target's slots, or the player's own if there is no target. */
    public static void beforeMenu(Player player, @Nullable LivingEntity target) {
        if (player instanceof ServerPlayer viewer) {
            AccessoriesEventHandler.onTracking(target != null ? target : viewer, viewer);
        }
    }
}
