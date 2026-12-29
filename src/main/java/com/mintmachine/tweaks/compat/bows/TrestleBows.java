package com.mintmachine.tweaks.compat.bows;

import java.util.function.Supplier;

import com.mintmachine.tweaks.PackTweaks;

import net.frostytrix.fletcherstrestle.material.ScriptedEffectCallbacks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Fletcher's Trestle bows with Create: a recipe type for Mechanical Crafters ({@link BowCraftingRecipe}), and tiers for
 * risers. A riser file with the effect {@code fletcherstrestle:scripted_callback} and the id
 * {@code mintmachine_tweaks:bow_tier_<1 to 5>} multiplies its bow's arrows by what the bow balance files say for that tier.
 */
public final class TrestleBows {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, PackTweaks.MOD_ID);
    static final Supplier<RecipeSerializer<BowCraftingRecipe>> CRAFTING =
            SERIALIZERS.register("bow_crafting", BowCraftingRecipe.Serializer::new);

    private TrestleBows() {
    }

    /** Called from the mod constructor when Create and Fletcher's Trestle are installed. */
    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
        for (int tier = 1; tier <= BowBalanceRules.TIERS; tier++) {
            int of = tier;
            ScriptedEffectCallbacks.register(ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, "bow_tier_" + tier),
                    new ScriptedEffectCallbacks.Handler() {
                        @Override
                        public void onProjectileFired(LivingEntity shooter, ItemStack weapon, Entity projectile) {
                            if (projectile instanceof AbstractArrow arrow) {
                                arrow.setBaseDamage(arrow.getBaseDamage() * BowBalance.balance.tier(of));
                            }
                        }
                    });
        }
    }
}
