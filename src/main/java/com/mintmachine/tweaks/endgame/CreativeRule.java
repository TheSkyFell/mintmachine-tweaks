package com.mintmachine.tweaks.endgame;

/**
 * Where the creative recipes work: in single player, always; in multiplayer (a dedicated server, or a single-player
 * world opened to LAN) only when the settings allow it.
 */
public final class CreativeRule {
    private CreativeRule() {}

    /** Whether the recipes are loaded at all: a dedicated server leaves them out unless multiplayer is allowed. */
    public static boolean loaded(boolean dedicatedServer, boolean multiplayerAllowed) {
        return multiplayerAllowed || !dedicatedServer;
    }

    /** Whether a player may craft one right now. */
    public static boolean craftable(boolean dedicatedServer, boolean openToLan, boolean multiplayerAllowed) {
        return multiplayerAllowed || (!dedicatedServer && !openToLan);
    }
}
