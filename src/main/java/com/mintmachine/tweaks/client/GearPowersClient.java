package com.mintmachine.tweaks.client;

import com.mintmachine.tweaks.gear.GearNetwork;
import com.mintmachine.tweaks.gear.GearTraits;
import com.mintmachine.tweaks.gear.KnifeCleaver;

import net.bettercombat.api.client.BetterCombatClientEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The client's half of the gear perks ({@link com.mintmachine.tweaks.gear.GearPowers}): tells the server about a swing
 * with a blade that has a beam, and about Cataclysm's helmet and boots keys while built armor answers to them.
 */
public final class GearPowersClient {
    private static KeyMapping helmet;
    private static KeyMapping boots;
    private static boolean searched;

    private GearPowersClient() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, e -> keys());
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.LeftClickEmpty.class, e -> swing(e.getEntity()));
        NeoForge.EVENT_BUS.addListener(AttackEntityEvent.class, e -> {
            if (e.getEntity().level().isClientSide) {
                swing(e.getEntity());
            }
        });
        NeoForge.EVENT_BUS.addListener(MovementInputUpdateEvent.class, e -> aiming(e.getEntity(), e.getInput()));
        if (ModList.get().isLoaded("bettercombat")) {
            BetterCombatSwings.register();
        }
    }

    /** Better Combat does its own swings, which aren't clicks to the game. */
    private static final class BetterCombatSwings {
        static void register() {
            BetterCombatClientEvents.ATTACK_START.register((player, hand) -> send(player));
        }
    }

    private static void swing(Player player) {
        if (player.getAttackStrengthScale(0.0F) >= 1.0F) {
            send(player);
        }
    }

    private static void send(Player player) {
        ItemStack blade = player.getMainHandItem();
        if (GearTraits.has(blade, GearTraits.TERRA_BEAM) || GearTraits.has(blade, GearTraits.GAIA_BEAM)) {
            PacketDistributor.sendToServer(new GearNetwork.Act(GearNetwork.SWING));
        }
    }

    private static void keys() {
        Minecraft game = Minecraft.getInstance();
        LocalPlayer player = game.player;
        if (player == null) {
            return;
        }
        if (!searched) {
            searched = true;
            for (KeyMapping key : game.options.keyMappings) {
                if (key.getName().equals("key.cataclysm.helmet_ability")) {
                    helmet = key;
                } else if (key.getName().equals("key.cataclysm.boots_ability")) {
                    boots = key;
                }
            }
        }
        // the clicks are only taken while built armor uses them, so Cataclysm's own armor still gets them otherwise
        if (helmet != null
                && (GearTraits.wears(player, EquipmentSlot.HEAD, GearTraits.GAZE_OF_HEAT)
                        || GearTraits.wears(player, EquipmentSlot.HEAD, GearTraits.GHOST_VISION))) {
            while (helmet.consumeClick()) {
                PacketDistributor.sendToServer(new GearNetwork.Act(GearNetwork.HELMET));
            }
        }
        if (boots != null && GearTraits.wears(player, EquipmentSlot.FEET, GearTraits.GHOST_STEP)) {
            while (boots.consumeClick()) {
                PacketDistributor.sendToServer(new GearNetwork.Act(GearNetwork.BOOTS));
            }
        }
    }

    /** Full speed while a knife is raised to throw, as with Hearth and Harvest's cleavers. */
    private static void aiming(Player player, Input input) {
        if (player.isUsingItem() && !player.isPassenger() && KnifeCleaver.throwsKnife(player.getUseItem())) {
            input.leftImpulse *= 5.0F;
            input.forwardImpulse *= 5.0F;
        }
    }
}
