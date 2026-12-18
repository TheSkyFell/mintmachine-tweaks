package com.mintmachine.tweaks.endgame;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The pack's finish: five Seals, one for each group of the quest book, struck together at the Master Mint (a Create
 * sequenced assembly, in the pack's data) into The Sovereign, a statue of the player who made it. Striking one is
 * announced to everyone and opens the recipes for the game's creative items ({@link SovereignCraftingRecipe}), which
 * work in single player only unless {@code config/mintmachine_tweaks/endgame.json} allows multiplayer. Bosses without a
 * trophy of their own drop a Boss Trophy ({@link BossTrophies}).
 */
public final class Endgame {
    private Endgame() {}

    public static void register(IEventBus modBus, boolean client) {
        EndgameSettings.load();
        EndgameContent.register(modBus);
        Mastery.register(NeoForge.EVENT_BUS);
        BossTrophies.register(NeoForge.EVENT_BUS);
        if (client) {
            com.mintmachine.tweaks.endgame.client.EndgameClient.register(modBus, NeoForge.EVENT_BUS);
        }
    }
}
