package com.mintmachine.tweaks.compat;

import com.alrex.parcool.common.Parkourability;

import net.minecraft.world.entity.player.Player;

/** Only to be touched when ParCool is there. */
public final class ParCoolGrip {
    private ParCoolGrip() {
    }

    /**
     * Whether ParCool says that the player can't glide now: they hang on a ledge or a bar, slide down a wall, ride a
     * zipline. It stops the game's own check, but not Caelus's, which then opens the elytra first.
     */
    public static boolean preventsGliding(Player player) {
        Parkourability parkour = Parkourability.get(player);
        return parkour != null && parkour.getBehaviorEnforcer().noFallFlyingMarks.enforce();
    }
}
