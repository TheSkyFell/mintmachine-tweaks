package net.p3pp3rf1y.sophisticatedcore.upgrades;

import net.minecraft.resources.ResourceLocation;

/** Stub of Sophisticated Core 1.5.52 (only the public signatures the mod uses). */
public interface IUpgradeCountLimitConfig {
    int getMaxUpgradesPerStorage(String storageType, ResourceLocation upgrade);

    int getMaxUpgradesInGroupPerStorage(String storageType, UpgradeGroup group);
}
