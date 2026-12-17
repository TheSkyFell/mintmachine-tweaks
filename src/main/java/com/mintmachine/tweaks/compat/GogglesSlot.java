package com.mintmachine.tweaks.compat;

import com.simibubi.create.content.equipment.goggles.GogglesItem;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.impl.ExpandedSimpleContainer;
import net.minecraft.world.entity.player.Player;

/**
 * The pack's Goggles accessory slot (kubejs/data/mintmachine/accessories/slot/goggles.json) takes Create's Engineer's
 * Goggles, Create Aeronautics' Aviator's Goggles and Create Submarine's Pressure Goggles (tag
 * accessories:goggles). Create counts its own goggles in any Curios slot and the Aeronautics Curios compat mod counts
 * the Aviator's Goggles there, but the Pressure Goggles count as goggles only as a helmet. This tells Create that
 * whatever is in the Goggles slot is goggles, so all three show Create's goggle overlay from there. Only loaded when
 * Create and Accessories are installed.
 */
public final class GogglesSlot {
    private GogglesSlot() {}

    private static final String SLOT = "goggles";

    public static void register() {
        GogglesItem.addIsWearingPredicate(GogglesSlot::wearing);
    }

    private static boolean wearing(Player player) {
        AccessoriesCapability capability = AccessoriesCapability.get(player);
        if (capability == null) {
            return false;
        }
        AccessoriesContainer container = capability.getContainers().get(SLOT);
        if (container == null) {
            return false;
        }
        ExpandedSimpleContainer items = container.getAccessories();
        for (int i = 0; i < items.getContainerSize(); i++) {
            if (!items.getItem(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
