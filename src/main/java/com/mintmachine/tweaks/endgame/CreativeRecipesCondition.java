package com.mintmachine.tweaks.endgame;

import com.mojang.serialization.MapCodec;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * {@code {"type": "mintmachine_tweaks:creative_recipes"}}: true in single player, and on a dedicated server only when
 * {@code creative_recipes_in_multiplayer} is on, so a server's players don't see recipes they can't use.
 */
public record CreativeRecipesCondition() implements ICondition {
    public static final CreativeRecipesCondition INSTANCE = new CreativeRecipesCondition();
    public static final MapCodec<CreativeRecipesCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public boolean test(IContext context) {
        return CreativeRule.loaded(FMLEnvironment.dist == Dist.DEDICATED_SERVER,
                EndgameSettings.creativeRecipesInMultiplayer());
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
