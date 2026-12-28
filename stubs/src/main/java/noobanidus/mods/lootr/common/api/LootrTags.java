package noobanidus.mods.lootr.common.api;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Compile-only stand-in: Lootr 1.21.1-1.11.38.128. */
public class LootrTags {
    public static class BlockEntity extends LootrTags {
        public static TagKey<BlockEntityType<?>> CONVERT_BLACKLIST;

        public static boolean isTagged(net.minecraft.world.level.block.entity.BlockEntity entity,
                                       TagKey<BlockEntityType<?>> tag) {
            throw new AssertionError("stub");
        }
    }
}
