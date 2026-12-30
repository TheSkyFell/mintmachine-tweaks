package net.silentchaos512.gear.api.property;

import java.util.Optional;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** Stub of Silent Gear 4.2.6's HarvestTier (only what the mods use). */
public record HarvestTier(String name, Optional<String> levelHint, TagKey<Block> incorrectForTool) {
}
