package com.mintmachine.tweaks.client;

import com.mintmachine.tweaks.compat.ParCoolGrip;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;

/**
 * A key (Alt + F) that turns the elytra off and on. While it's off, Space in midair doesn't open it, so a jetpack on
 * the same key can be used alone; turning it off while gliding folds it. On, everything is as without this mod, and
 * the jetpacks boost the glide. Hanging on a ledge with ParCool, Space climbs up and leaves it closed.
 *
 * <p>Covers whatever glides through Minecraft's own check: a worn elytra, one in an accessory slot (Caelus) and the
 * glide of other mods' armor. Client only, so it works on any server.
 */
public final class ElytraKey {
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ENABLED;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ENABLED = builder.comment(
                        "Whether Space in midair opens a worn elytra. The elytra key (Alt + F by default) switches"
                                + " this in game.")
                .define("elytraEnabled", true);
        SPEC = builder.build();
    }

    private static final KeyMapping KEY = new KeyMapping("key.mintmachine_tweaks.toggle_elytra",
            KeyConflictContext.IN_GAME, KeyModifier.ALT, InputConstants.Type.KEYSYM, InputConstants.KEY_F,
            "key.categories.movement");

    private static final boolean PARCOOL = ModList.get().isLoaded("parcool");

    /** Whether the player was told in this world that the elytra is off. */
    private static boolean reminded;

    private ElytraKey() {
    }

    public static void register(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);
        modBus.addListener(RegisterKeyMappingsEvent.class, e -> e.register(KEY));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, e -> {
            while (KEY.consumeClick()) {
                LocalPlayer player = Minecraft.getInstance().player;
                if (player != null) {
                    toggle(player);
                }
            }
        });
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, e -> reminded = false);
    }

    /**
     * Asked when the player presses Space and the game is about to try to open an elytra.
     *
     * @return true to leave the elytra closed
     */
    public static boolean keepsClosed(LocalPlayer player) {
        if (PARCOOL && ParCoolGrip.preventsGliding(player)) {
            return true;
        }
        if (isEnabled()) {
            return false;
        }
        if (!reminded && !player.onGround()) {
            reminded = true;
            tell(player, false);
        }
        return true;
    }

    private static void toggle(LocalPlayer player) {
        boolean enabled = !isEnabled();
        ENABLED.set(enabled);
        SPEC.save();
        reminded = true;
        if (!enabled && player.isFallFlying()) {
            // The game's own way to stop: the server folds the elytra when it's asked to open one that is open
            player.connection.send(new ServerboundPlayerCommandPacket(player,
                    ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
            player.stopFallFlying();
        }
        tell(player, enabled);
    }

    /** Whether Space in midair opens the elytra (the key's setting); shown by the HUD's elytra badge. */
    public static boolean isEnabled() {
        return !SPEC.isLoaded() || ENABLED.get();
    }

    private static void tell(LocalPlayer player, boolean enabled) {
        player.displayClientMessage(enabled
                ? Component.translatable("message.mintmachine_tweaks.elytra_on").withStyle(ChatFormatting.GREEN)
                : Component.translatable("message.mintmachine_tweaks.elytra_off", KEY.getTranslatedKeyMessage())
                        .withStyle(ChatFormatting.GOLD), true);
    }
}
