package com.mintmachine.tweaks.gear;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

/** Which of Botania's armor sets a piece of built armor belongs to. */
public final class BotaniaSets {
    private BotaniaSets() {
    }

    public static boolean counts(Object setPiece, Player player, EquipmentSlot slot) {
        String kind = setPiece.getClass().getName();
        String trait = kind.contains(".Terrasteel") ? GearTraits.WILL_OF_THE_ANCIENTS
                : kind.contains(".Elementium") ? GearTraits.FAIRY_BLESSING
                : kind.contains(".Manasteel") ? GearTraits.MANA_AFFINITY : null;
        return trait != null && GearTraits.wears(player, slot, trait);
    }
}
