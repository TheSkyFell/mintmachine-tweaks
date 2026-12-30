package com.mintmachine.tweaks.endgame;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * The Sovereign as an item. It comes off the Master Mint unstruck; the first player to hold it strikes it: it takes
 * their shape and skin and is engraved with their name and the day, and they earn the "Mint & Machine" advancement
 * ({@link Mastery#strike}). A struck Sovereign keeps its engraving whoever holds it after that.
 */
public class SovereignItem extends BlockItem {
    public SovereignItem(Block block, Properties props) {
        super(block, props);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide()
                || stack.has(EndgameContent.ENGRAVING.get())
                || !(entity instanceof ServerPlayer player)) {
            return;
        }
        Engraving engraving = new Engraving(player.getGameProfile().getName(),
                GameDays.dayOf(player.server.overworld().getDayTime()));
        stack.set(DataComponents.PROFILE, new ResolvableProfile(player.getGameProfile()));
        stack.set(EndgameContent.ENGRAVING.get(), engraving);
        Mastery.strike(player, engraving);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Engraving e = stack.get(EndgameContent.ENGRAVING.get());
        if (e == null) {
            lines.add(Component.translatable("item.mintmachine_tweaks.sovereign.unstruck")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }
        lines.add(Component.translatable("item.mintmachine_tweaks.sovereign.struck_by", e.name())
                .withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable("item.mintmachine_tweaks.sovereign.struck_on", e.day())
                .withStyle(ChatFormatting.GRAY));
    }
}
