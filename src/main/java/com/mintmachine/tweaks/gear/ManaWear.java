package com.mintmachine.tweaks.gear;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/** The way from Silent Gear's wear to Botania's mana; see {@link GearTraits#MANA_FED}. */
public final class ManaWear {
    private static final boolean BOTANIA = ModList.get().isLoaded("botania");

    private ManaWear() {
    }

    public static int pay(ItemStack gear, int wear, LivingEntity holder) {
        if (!BOTANIA
                || wear <= 0
                || !(holder instanceof Player)
                || holder.level().isClientSide
                || !GearTraits.has(gear, GearTraits.MANA_FED)) {
            return wear;
        }
        return BotaniaPowers.payWear(gear, wear, holder);
    }
}
