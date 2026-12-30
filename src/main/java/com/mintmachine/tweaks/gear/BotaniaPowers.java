package com.mintmachine.tweaks.gear;

import com.mintmachine.tweaks.mixin.TerraTruncatorAccessor;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import velrondevs.botania.api.mana.ManaDiscountEvent;
import velrondevs.botania.api.mana.ManaItemHandler;
import velrondevs.botania.common.entity.ManaBurstEntity;
import velrondevs.botania.common.item.equipment.tool.ToolCommons;
import velrondevs.botania.common.item.equipment.tool.terrasteel.TerraBladeItem;

/**
 * The part of {@link GearPowers} that runs on Botania: mana, the terra blade's beam and the truncator's tree felling.
 */
final class BotaniaPowers {
    private static final int MANA_PER_WEAR = 70;
    private static final int MENDING_TICKS = 10;
    private static final int BEAM_MANA = 100;
    private static final int FELLING_MANA = 1000;
    private static final Map<ServerPlayer, Long> NEXT_BEAM = new WeakHashMap<>();

    private BotaniaPowers() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(ManaDiscountEvent.class, event -> {
            if (GearTraits.wearsSet(event.getEntityPlayer(), GearTraits.WILL_OF_THE_ANCIENTS)) {
                event.setDiscount(event.getDiscount() + 0.2F);
            } else if (GearTraits.wearsSet(event.getEntityPlayer(), GearTraits.MANA_AFFINITY)) {
                event.setDiscount(event.getDiscount() + 0.1F);
            }
        });
    }

    /** Mana in place of wear; returns the wear that is left. */
    static int payWear(ItemStack gear, int wear, LivingEntity holder) {
        return ToolCommons.damageItemIfPossible(gear, wear, holder, MANA_PER_WEAR);
    }

    static void tick(ServerPlayer player) {
        if (player.tickCount % MENDING_TICKS == 0) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack gear = player.getInventory().getItem(i);
                if (!gear.isEmpty() && gear.isDamaged() && GearTraits.has(gear, GearTraits.MANA_FED)) {
                    int mend = GearRules.mended(gear.getDamageValue(), MENDING_TICKS);
                    if (ManaItemHandler.instance()
                            .requestManaExactForTool(gear, player, mend * MANA_PER_WEAR * 2, true)) {
                        gear.setDamageValue(gear.getDamageValue() - mend);
                    }
                }
            }
        }
        if (player.tickCount % 10 == 0 && GearTraits.wearsSet(player, GearTraits.WILL_OF_THE_ANCIENTS)) {
            int food = player.getFoodData().getFoodLevel();
            if (player.tickCount % 80 == 0 && food > 0 && food < 18 && player.isHurt()) {
                player.heal(1.0F);
            }
            ManaItemHandler.instance().dispatchManaExact(player.getItemBySlot(EquipmentSlot.HEAD), player, 10, true);
        }
    }

    static void fell(ServerLevel level, ServerPlayer player, ItemStack axe, BlockPos pos, boolean gaia) {
        if (!TerraTruncatorAccessor.mintmachine$isTicking()
                && ManaItemHandler.instance().requestManaExactForTool(axe, player, FELLING_MANA, true)) {
            TerraTruncatorAccessor.mintmachine$fell(
                    level, player, axe, pos.immutable(), gaia ? 64 : 32, gaia ? 20 : 10);
        }
    }

    /** The whole column of the same sand or gravel, twelve up and down. */
    static void column(ServerLevel level, ServerPlayer player, ItemStack shovel, BlockPos pos, BlockState state) {
        ToolCommons.removeBlocksInIteration(
                player, shovel, level, pos, new Vec3i(0, -12, 0), new Vec3i(1, 12, 1), s -> s.is(state.getBlock()));
    }

    static void beam(ServerPlayer player) {
        ItemStack blade = player.getMainHandItem();
        boolean gaia = GearTraits.has(blade, GearTraits.GAIA_BEAM);
        if (player.isSpectator() || !gaia && !GearTraits.has(blade, GearTraits.TERRA_BEAM)) {
            return;
        }
        long now = player.level().getGameTime();
        Item lens = GearPowers.item("botania", gaia ? "gaia_terra_sword" : "terra_sword");
        if (lens == Items.AIR || now < NEXT_BEAM.getOrDefault(player, 0L)
                || !ManaItemHandler.instance().requestManaExactForTool(blade, player, BEAM_MANA, true)) {
            return;
        }
        NEXT_BEAM.put(player, now + GearRules.beamCooldown(player.getCurrentItemAttackStrengthDelay()));
        ManaBurstEntity burst = TerraBladeItem.getBurst(player, new ItemStack(lens));
        player.level().addFreshEntity(burst);
        SoundEvent sound =
                BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath("botania", "terrablade"));
        if (sound != null) {
            player.level()
                    .playSound(
                            null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }
}
