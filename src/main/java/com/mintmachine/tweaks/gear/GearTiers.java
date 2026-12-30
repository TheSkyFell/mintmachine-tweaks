package com.mintmachine.tweaks.gear;

import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.api.property.HarvestTierPropertyValue;
import net.silentchaos512.gear.setup.gear.GearProperties;
import net.silentchaos512.gear.util.GearData;

/**
 * The pack's tier (1 to 5) of a built tool: its metal's file says it in the harvest tier's level hint. Needs Silent
 * Gear.
 */
final class GearTiers {
    private GearTiers() {
    }

    static int of(ItemStack gear) {
        HarvestTierPropertyValue tier = GearData.getProperties(gear).get(GearProperties.HARVEST_TIER);
        if (tier == null) {
            return 1;
        }
        try {
            return Integer.parseInt(tier.value().levelHint().orElse("1"));
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
