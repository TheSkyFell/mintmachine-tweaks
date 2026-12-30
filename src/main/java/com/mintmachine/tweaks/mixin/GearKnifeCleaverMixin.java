package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.gear.KnifeCleaver;

import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Silent Gear's knife (and dagger, which the tag leaves out): thrown and kept in crafting like a cleaver, see {@link
 * KnifeCleaver}. The class has none of these methods itself.
 */
@Pseudo
@Mixin(targets = "net.silentchaos512.gear.item.gear.GearDaggerItem", remap = false)
public abstract class GearKnifeCleaverMixin extends Item {
    private GearKnifeCleaverMixin(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResultHolder<ItemStack> raised = KnifeCleaver.raise(player, hand);
        return raised != null ? raised : super.use(level, player, hand);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity holder, int timeLeft) {
        KnifeCleaver.release(stack, level, holder, getUseDuration(stack, holder) - timeLeft);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity holder) {
        return KnifeCleaver.throwsKnife(stack) ? 72000 : super.getUseDuration(stack, holder);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return KnifeCleaver.throwsKnife(stack) ? UseAnim.SPEAR : super.getUseAnimation(stack);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return KnifeCleaver.throwsKnife(stack) || super.hasCraftingRemainingItem(stack);
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return KnifeCleaver.throwsKnife(stack)
                ? KnifeCleaver.afterCrafting(stack)
                : super.getCraftingRemainingItem(stack);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return KnifeCleaver.isLoyalty(enchantment) && KnifeCleaver.throwsKnife(stack)
                || super.supportsEnchantment(stack, enchantment);
    }
}
