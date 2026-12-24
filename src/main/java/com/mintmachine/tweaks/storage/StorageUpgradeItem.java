package com.mintmachine.tweaks.storage;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

/** Used on placed storage, it makes the next step of it. */
public class StorageUpgradeItem extends Item {
    private final StorageUpgrade upgrade;

    StorageUpgradeItem(StorageUpgrade upgrade, Properties properties) {
        super(properties);
        this.upgrade = upgrade;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.mintmachine_tweaks.storage_tier_upgrade.tooltip",
                upgrade.from().getFirst().title(), upgrade.to().title()).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        return upgrade.use(stack, context);
    }
}
