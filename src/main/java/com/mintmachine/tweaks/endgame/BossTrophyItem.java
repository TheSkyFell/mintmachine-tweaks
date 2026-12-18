package com.mintmachine.tweaks.endgame;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/** A boss trophy item, named after its boss ("Ignis Trophy"). */
public class BossTrophyItem extends BlockItem {
    public BossTrophyItem(Block block, Properties props) {
        super(block, props);
    }

    /** A trophy of this boss. */
    public static ItemStack of(EntityType<?> type) {
        ItemStack stack = new ItemStack(EndgameContent.BOSS_TROPHY_ITEM.get());
        stack.set(EndgameContent.TROPHY_OF.get(), BuiltInRegistries.ENTITY_TYPE.getKey(type));
        return stack;
    }

    @Nullable
    public static EntityType<?> bossOf(ItemStack stack) {
        ResourceLocation id = stack.get(EndgameContent.TROPHY_OF.get());
        return id == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
    }

    @Override
    public Component getName(ItemStack stack) {
        EntityType<?> type = bossOf(stack);
        return type == null ? super.getName(stack)
                : Component.translatable("item.mintmachine_tweaks.boss_trophy.named", type.getDescription());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ResourceLocation id = stack.get(EndgameContent.TROPHY_OF.get());
        if (id != null && bossOf(stack) == null) {
            lines.add(Component.translatable("item.mintmachine_tweaks.boss_trophy.missing", id.toString())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
