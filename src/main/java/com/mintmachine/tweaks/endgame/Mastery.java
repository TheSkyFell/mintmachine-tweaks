package com.mintmachine.tweaks.endgame;

import com.mintmachine.tweaks.PackTweaks;

import java.util.List;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * What striking a Sovereign earns: the "Mint & Machine" advancement ({@value #ADVANCEMENT_PATH}, a challenge the
 * game announces), a message and a fanfare for everyone else on the server, and the creative items' recipes in the
 * player's recipe book. Players who struck one before new creative recipes were added get them when they next join.
 */
public final class Mastery {
    private Mastery() {}

    private static final Logger LOGGER = LogUtils.getLogger();
    static final String ADVANCEMENT_PATH = "endgame/sovereign";
    public static final ResourceLocation ADVANCEMENT =
            ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, ADVANCEMENT_PATH);
    static final String CRITERION = "struck";

    static void register(IEventBus game) {
        game.addListener(Mastery::onLogin);
    }

    /** Whether this player has struck a Sovereign. */
    public static boolean has(ServerPlayer player) {
        AdvancementHolder holder = player.server.getAdvancements().get(ADVANCEMENT);
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    /** Whether this player may craft a creative item here and now. */
    public static boolean mayCraftCreative(ServerPlayer player) {
        MinecraftServer server = player.server;
        return CreativeRule.craftable(server.isDedicatedServer(), server.isPublished(),
                EndgameSettings.creativeRecipesInMultiplayer()) && has(player);
    }

    /** A player has just struck a Sovereign. */
    static void strike(ServerPlayer player, Engraving engraving) {
        MinecraftServer server = player.server;
        AdvancementHolder holder = server.getAdvancements().get(ADVANCEMENT);
        if (holder == null) {
            LOGGER.error("[Endgame] The advancement {} is missing", ADVANCEMENT);
        } else {
            player.getAdvancements().award(holder, CRITERION);
        }
        awardCreativeRecipes(player);
        LOGGER.info("[Endgame] {} struck a Sovereign on day {}", engraving.name(), engraving.day());
        if (!EndgameSettings.announce()) {
            return;
        }
        server.getPlayerList().broadcastSystemMessage(Component.translatable("mintmachine_tweaks.announce",
                player.getDisplayName(), engraving.day()).withStyle(ChatFormatting.GOLD), false);
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (other != player) {
                other.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 1.0f, 1.0f);
            }
        }
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && has(player)) {
            awardCreativeRecipes(player);
        }
    }

    /** Puts the creative items' recipes in the player's recipe book (those loaded here; none on a closed server). */
    private static void awardCreativeRecipes(ServerPlayer player) {
        List<RecipeHolder<?>> recipes = player.server.getRecipeManager().getRecipes().stream()
                .filter(h -> h.value() instanceof SovereignCraftingRecipe)
                .toList();
        if (!recipes.isEmpty()) {
            player.awardRecipes(recipes);
        }
    }
}
