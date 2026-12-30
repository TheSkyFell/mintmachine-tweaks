package com.mintmachine.tweaks.gear;

import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * More perks of built gear: flight for a full suit of awakened supremium, in place of Mystical Agriculture's flight
 * augment; the bonuses of the Twilight Forest's knightmetal and the Undergarden's forgotten metal, with those mods'
 * numbers. Built shears and shields also work from a dispenser, as the plain ones do.
 */
public final class MetalPowers {
    private static final ResourceLocation FLIGHT = ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, "skyborne");
    private static final int LOOK_EVERY = 10;
    private static final String UNDERGARDEN = "undergarden";

    private MetalPowers() {
    }

    public static void register(IEventBus modBus) {
        if (!ModList.get().isLoaded("silentgear")) {
            return;
        }
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, MetalPowers::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(LivingIncomingDamageEvent.class, MetalPowers::onAttack);
        NeoForge.EVENT_BUS.addListener(PlayerEvent.BreakSpeed.class, MetalPowers::onDig);
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> {
            Item shears = GearPowers.item("silentgear", "shears");
            Item shield = GearPowers.item("silentgear", "shield");
            if (shears != Items.AIR) {
                DispenserBlock.registerBehavior(shears, new ShearsDispenseItemBehavior());
            }
            if (shield != Items.AIR) {
                DispenserBlock.registerBehavior(shield, ArmorItem.DISPENSE_ITEM_BEHAVIOR);
            }
        }));
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % LOOK_EVERY != 0) {
            return;
        }
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null) {
            return;
        }
        boolean wears = GearTraits.wearsSet(player, GearTraits.SKYBORNE);
        if (wears && !flight.hasModifier(FLIGHT)) {
            flight.addTransientModifier(new AttributeModifier(FLIGHT, 1.0, AttributeModifier.Operation.ADD_VALUE));
        } else if (!wears && flight.hasModifier(FLIGHT)) {
            flight.removeModifier(FLIGHT);
        }
    }

    private static void onAttack(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide || !(event.getSource().getDirectEntity() instanceof LivingEntity attacker)
                || event.getSource().getEntity() != attacker) {
            return;
        }
        ItemStack weapon = attacker.getMainHandItem();
        if (GearTraits.has(weapon, GearTraits.KNIGHTLY)) {
            event.setAmount(event.getAmount() + GearRules.knightlyBonus(weapon.canPerformAction(ItemAbilities.AXE_DIG),
                    target.getArmorCoverPercentage() > 0.0F));
        }
        EntityType<?> type = target.getType();
        if (GearTraits.has(weapon, GearTraits.UNDERGARDEN_MIGHT) && !type.is(Tags.EntityTypes.BOSSES)
                && BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals(UNDERGARDEN)) {
            event.setAmount(event.getAmount() * GearRules.UNDERGARDEN_MIGHT);
        }
    }

    private static void onDig(PlayerEvent.BreakSpeed event) {
        if (BuiltInRegistries.BLOCK.getKey(event.getState().getBlock()).getNamespace().equals(UNDERGARDEN)
                && GearTraits.has(event.getEntity().getMainHandItem(), GearTraits.UNDERGARDEN_MIGHT)
                && event.getEntity().getMainHandItem().isCorrectToolForDrops(event.getState())) {
            event.setNewSpeed(event.getNewSpeed() * GearRules.UNDERGARDEN_MIGHT);
        }
    }
}
