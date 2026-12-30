package net.silentchaos512.gear.item.gear;

import java.util.function.Supplier;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.silentchaos512.gear.api.item.GearType;

/** Stub of Silent Gear 4.2.6's GearSwordItem (only what the mods use). */
public class GearSwordItem extends SwordItem {
    public GearSwordItem(Supplier<GearType> gearType) {
        super(Tiers.WOOD, new Item.Properties());
        throw new UnsupportedOperationException("stub");
    }
}
