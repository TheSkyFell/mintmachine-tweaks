package com.mintmachine.tweaks.gear;

import alabaster.hearthandharvest.common.entity.cleaver.ThrownCleaver;

import java.util.List;

import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * Kitchen knives do what Hearth and Harvest's cleavers do, so the pack doesn't need a cleaver beside every knife:
 * raised and thrown (Loyalty brings them back), used in crafting without being used up, and half as much meat again
 * from farm animals. Unlike a cleaver, a knife leaves the hide. Which items count is the tag
 * {@code mintmachine_tweaks:knives_with_cleaver_jobs}; the mixins on Farmer's Delight's and Silent Gear's knives call
 * in here.
 */
public final class KnifeCleaver {
    public static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, "knives_with_cleaver_jobs"));
    private static final TagKey<EntityType<?>> BUTCHERED = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath("hearthandharvest", "can_be_butchered"));
    private static final int AIM_TICKS = 5;
    private static final boolean LOADED = ModList.get().isLoaded("hearthandharvest");

    private KnifeCleaver() {
    }

    public static void register() {
        if (LOADED) {
            NeoForge.EVENT_BUS.addListener(EventPriority.LOW, LivingDropsEvent.class, KnifeCleaver::onDrops);
        }
    }

    public static boolean throwsKnife(ItemStack stack) {
        return LOADED && !stack.isEmpty() && stack.is(KNIVES);
    }

    /** Null: this item has nothing to do with it. */
    public static InteractionResultHolder<ItemStack> raise(Player player, InteractionHand hand) {
        ItemStack knife = player.getItemInHand(hand);
        if (!throwsKnife(knife)) {
            return null;
        }
        if (knife.isDamageableItem() && knife.getDamageValue() >= knife.getMaxDamage() - 1) {
            return InteractionResultHolder.fail(knife);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(knife);
    }

    public static void release(ItemStack knife, Level level, LivingEntity holder, int ticksRaised) {
        if (level.isClientSide
                || !(holder instanceof Player player)
                || ticksRaised < AIM_TICKS
                || !throwsKnife(knife)) {
            return;
        }
        player.awardStat(Stats.ITEM_USED.get(knife.getItem()));
        knife.hurtAndBreak(
                1, player, player.getOffhandItem() == knife ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
        if (knife.isEmpty()) {
            return;
        }
        Entity thrown = Throw.at(level, player, knife);
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(
                ResourceLocation.fromNamespaceAndPath("hearthandharvest", "items.cleaver.throw"));
        if (sound != null) {
            level.playSound(null, thrown, sound, SoundSource.PLAYERS, 1.0F, 1.2F);
        }
        if (!player.getAbilities().instabuild) {
            player.getInventory().removeItem(knife);
        }
    }

    /** On its own, so that this class loads without Hearth and Harvest: JEI asks every knife about enchantments. */
    private static final class Throw {
        static Entity at(Level level, Player player, ItemStack knife) {
            ThrownCleaver thrown = new ThrownCleaver(level, player, knife);
            thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.0F, 1.0F);
            level.addFreshEntity(thrown);
            return thrown;
        }
    }

    /** What a crafting recipe leaves of the knife: the knife with one more wear. */
    public static ItemStack afterCrafting(ItemStack knife) {
        ItemStack left = knife.copyWithCount(1);
        if (left.isDamageableItem()) {
            if (left.getDamageValue() + 1 >= left.getMaxDamage()) {
                return ItemStack.EMPTY;
            }
            left.setDamageValue(left.getDamageValue() + 1);
        }
        return left;
    }

    public static boolean isLoyalty(Holder<Enchantment> enchantment) {
        return LOADED && enchantment.is(Enchantments.LOYALTY);
    }

    private static void onDrops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player)
                || event.getSource().getDirectEntity() != player
                || !event.getEntity().getType().is(BUTCHERED)
                || !throwsKnife(player.getMainHandItem())
                || player.getMainHandItem()
                        .getItem()
                        .getClass()
                        .getSimpleName()
                        .equals("CleaverItem")) { // those see to it themselves
            return;
        }
        List<ItemEntity> meat = event.getDrops().stream().filter(d -> d.getItem().is(ItemTags.MEAT)).toList();
        int extra = GearRules.extraMeat(meat.stream().mapToInt(d -> d.getItem().getCount()).sum());
        if (extra > 0) {
            ItemEntity first = meat.getFirst();
            ItemEntity more = new ItemEntity(
                    event.getEntity().level(),
                    first.getX(),
                    first.getY(),
                    first.getZ(),
                    first.getItem().copyWithCount(extra));
            more.setDefaultPickUpDelay();
            event.getDrops().add(more);
        }
    }
}
