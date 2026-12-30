package com.mintmachine.tweaks.storage;

import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

/**
 * Lets Botania's upgrade items for Terrasteel and Gaia work on limited barrels and shulker boxes, which Botania doesn't
 * have.
 */
final class BotaniaUpgradeItems {
    private static final Map<ResourceLocation, StorageUpgrade> UPGRADES = Map.of(
            botania("elementium_to_terrasteel_tier_upgrade"), upgradeTo(StorageMetal.TERRASTEEL),
            botania("terrasteel_to_gaia_tier_upgrade"), upgradeTo(StorageMetal.GAIA));

    private BotaniaUpgradeItems() {}

    private static ResourceLocation botania(String item) {
        return ResourceLocation.fromNamespaceAndPath("botania", item);
    }

    private static StorageUpgrade upgradeTo(StorageMetal metal) {
        return new StorageUpgrade(List.of(metal.before()), StorageFamily.of(metal));
    }

    static void use(UseItemOnBlockEvent event) {
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_BEFORE_BLOCK) {
            return;
        }
        StorageUpgrade upgrade = UPGRADES.get(BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem()));
        if (upgrade == null) {
            return;
        }
        String kind = StorageFamily.kindOf(event.getLevel().getBlockState(event.getPos()).getBlock());
        if (kind != null && StorageFamily.isMissingInBotania(kind)) {
            InteractionResult result = upgrade.use(event.getItemStack(), event.getUseOnContext());
            event.cancelWithResult(
                    result.consumesAction() ? ItemInteractionResult.SUCCESS : ItemInteractionResult.FAIL);
        }
    }
}
