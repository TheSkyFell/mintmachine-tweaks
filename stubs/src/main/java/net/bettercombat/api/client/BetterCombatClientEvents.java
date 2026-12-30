package net.bettercombat.api.client;

import net.bettercombat.api.AttackHand;
import net.bettercombat.api.event.Publisher;
import net.minecraft.client.player.LocalPlayer;

/** Stub of Better Combat 2.4.0's BetterCombatClientEvents (only what the mods use). */
public class BetterCombatClientEvents {
    public static final Publisher<PlayerAttackStart> ATTACK_START = null;

    @FunctionalInterface
    public interface PlayerAttackStart {
        void onPlayerAttackStart(LocalPlayer player, AttackHand hand);
    }
}
