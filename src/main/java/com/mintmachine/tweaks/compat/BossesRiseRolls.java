package com.mintmachine.tweaks.compat;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Reads Bosses'Rise's dodge charges for the HUD. Its code is all rights reserved, so it's reached by reflection and
 * never built against: RollAttachment.fromPlayer(player), rollCount() and getCooldown(i), and the server setting that
 * allows rolling. If any of that is missing or fails, this logs once and reads nothing, and Bosses'Rise's own counter
 * comes back (see HudTrackers).
 */
public final class BossesRiseRolls {
    private static final String ATTACHMENT = "net.unusual.block_factorys_bosses.attachment.entity.RollAttachment";
    private static final String SERVER_SETTINGS = "net.unusual.block_factorys_bosses.configuration.ServerConfiguration";

    private static Method fromPlayer;
    private static Method rollCount;
    private static Method cooldown;
    private static ModConfigSpec.BooleanValue canRoll;
    private static boolean looked;
    private static boolean broken;

    private BossesRiseRolls() {
    }

    /** Whether the charges can be read: Bosses'Rise is there and nothing has failed. */
    public static boolean works() {
        return find();
    }

    /**
     * The player's charges as Bosses'Rise keeps them (one cooldown each, sorted; 0 is ready), or null when there's
     * nothing to show: rolling is off on the server, its settings haven't arrived yet, or the lookup failed.
     */
    public static List<Float> cooldowns(Player player) {
        if (!find()) {
            return null;
        }
        try {
            if (canRoll != null && !canRoll.get()) {
                return null;
            }
        } catch (IllegalStateException notLoadedYet) {
            return null;
        }
        try {
            Object rolls = fromPlayer.invoke(null, player);
            if (rolls == null) {
                return null;
            }
            int count = (Integer) rollCount.invoke(rolls);
            List<Float> list = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                list.add((Float) cooldown.invoke(rolls, i));
            }
            return list;
        } catch (ReflectiveOperationException | RuntimeException e) {
            fail(e);
            return null;
        }
    }

    private static boolean find() {
        if (!looked) {
            looked = true;
            try {
                Class<?> attachment = Class.forName(ATTACHMENT);
                fromPlayer = attachment.getMethod("fromPlayer", Player.class);
                rollCount = attachment.getMethod("rollCount");
                cooldown = attachment.getMethod("getCooldown", int.class);
                if (Class.forName(SERVER_SETTINGS).getField("CAN_USE_ROLL").get(null)
                        instanceof ModConfigSpec.BooleanValue value) {
                    canRoll = value;
                }
            } catch (ReflectiveOperationException | LinkageError e) {
                fail(e);
            }
        }
        return !broken;
    }

    private static void fail(Throwable e) {
        if (!broken) {
            broken = true;
            PackTweaks.LOG.error("[Pack Tweaks] Can't read Bosses'Rise's dodge charges ({}); its own counter stays",
                    e.toString());
        }
    }
}
