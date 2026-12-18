package com.mintmachine.tweaks.endgame.client;

import java.util.HashSet;
import java.util.Set;

import com.mintmachine.tweaks.endgame.EndgameContent;
import com.mintmachine.tweaks.endgame.SovereignCraftingRecipe;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Client side: the statue and trophy renderers, and a tooltip line on items a Sovereign's recipes make. */
public final class EndgameClient {
    private EndgameClient() {}

    /** Items the loaded creative recipes make (null: not worked out since the recipes last arrived). */
    private static Set<Item> creativeResults;

    public static void register(IEventBus modBus, IEventBus game) {
        modBus.addListener(EndgameClient::onRenderers);
        modBus.addListener(EndgameClient::onExtensions);
        game.addListener(EndgameClient::onTooltip);
        game.addListener((RecipesUpdatedEvent e) -> creativeResults = null);
    }

    private static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(EndgameContent.SOVEREIGN_BE.get(), StatueRenderer::new);
        event.registerBlockEntityRenderer(EndgameContent.BOSS_TROPHY_BE.get(), TrophyRenderer::new);
    }

    private static void onExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private StatueItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new StatueItemRenderer();
                }
                return renderer;
            }
        }, EndgameContent.SOVEREIGN_ITEM.get());
        event.registerItem(new IClientItemExtensions() {
            private TrophyItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new TrophyItemRenderer();
                }
                return renderer;
            }
        }, EndgameContent.BOSS_TROPHY_ITEM.get());
    }

    private static void onTooltip(ItemTooltipEvent event) {
        Item item = event.getItemStack().getItem();
        if (item == EndgameContent.SOVEREIGN_BLANK.get()
                || EndgameContent.SEALS.stream().anyMatch(s -> s.get() == item)) {
            event.getToolTip().add(1, Component.translatable(item.getDescriptionId() + ".desc")
                    .withStyle(ChatFormatting.GRAY));
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Set<Item> results = creativeResults;
        if (results == null) {
            results = new HashSet<>();
            for (RecipeHolder<?> h : mc.level.getRecipeManager().getRecipes()) {
                if (h.value() instanceof SovereignCraftingRecipe r) {
                    results.add(r.getResultItem(mc.level.registryAccess()).getItem());
                }
            }
            creativeResults = results;
        }
        if (results.contains(item)) {
            event.getToolTip().add(Component.translatable("mintmachine_tweaks.tooltip.creative_recipe")
                    .withStyle(ChatFormatting.GOLD));
        }
    }
}
