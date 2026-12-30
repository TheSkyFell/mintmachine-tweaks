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
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Farmer's Delight's knives: thrown and kept in crafting like a cleaver, see {@link KnifeCleaver}. The class has only
 * the last of these methods itself.
 */
@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.common.item.KnifeItem", remap = false)
public abstract class FarmersKnifeCleaverMixin extends Item {
    private FarmersKnifeCleaverMixin(Item.Properties properties) {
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

    @Inject(method = "supportsEnchantment", at = @At("HEAD"), cancellable = true, remap = false)
    private void mintmachine$loyalty(
            ItemStack stack, Holder<Enchantment> enchantment, CallbackInfoReturnable<Boolean> cir) {
        if (KnifeCleaver.isLoyalty(enchantment) && KnifeCleaver.throwsKnife(stack)) {
            cir.setReturnValue(true);
        }
    }
}
