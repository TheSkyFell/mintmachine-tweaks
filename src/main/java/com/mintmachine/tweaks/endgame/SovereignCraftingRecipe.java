package com.mintmachine.tweaks.endgame;

import com.mojang.serialization.MapCodec;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * A shaped crafting recipe that only a player who has struck a Sovereign can use, and (unless the settings allow
 * multiplayer) only in single player. The pack writes the creative items' recipes in this type
 * ({@code "type": "mintmachine_tweaks:sovereign_crafting"}, otherwise exactly like {@code minecraft:crafting_shaped}).
 *
 * <p>It matches only at a crafting grid with a player behind it: the crafting table and the inventory grid (whose
 * player {@code CraftingMenuMixin} and NeoForge pass along). Machines and other mods' crafting grids never see it
 * match, so it can't be automated.
 */
public class SovereignCraftingRecipe extends ShapedRecipe {
    public SovereignCraftingRecipe(ShapedRecipe shaped) {
        super(
                shaped.getGroup(),
                shaped.category(),
                shaped.pattern,
                shaped.getResultItem(null),
                shaped.showNotification());
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        Player player = CommonHooks.getCraftingPlayer();
        return player instanceof ServerPlayer sp && Mastery.mayCraftCreative(sp) && super.matches(input, level);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return EndgameContent.SOVEREIGN_CRAFTING.get();
    }

    public static class Serializer implements RecipeSerializer<SovereignCraftingRecipe> {
        private static final MapCodec<SovereignCraftingRecipe> CODEC =
                ShapedRecipe.Serializer.CODEC.xmap(SovereignCraftingRecipe::new, r -> r);
        private static final StreamCodec<RegistryFriendlyByteBuf, SovereignCraftingRecipe> STREAM_CODEC =
                ShapedRecipe.Serializer.STREAM_CODEC.map(SovereignCraftingRecipe::new, r -> r);

        @Override
        public MapCodec<SovereignCraftingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SovereignCraftingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
