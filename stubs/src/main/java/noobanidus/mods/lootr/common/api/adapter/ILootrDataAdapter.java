package noobanidus.mods.lootr.common.api.adapter;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

/** Compile-only stand-in: Lootr 1.21.1-1.11.38.128. */
public interface ILootrDataAdapter<T> {
    ResourceKey<LootTable> getLootTable(T object);
}
