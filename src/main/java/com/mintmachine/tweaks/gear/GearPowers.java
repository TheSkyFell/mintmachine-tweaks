package com.mintmachine.tweaks.gear;


import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.BaseTorchBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * What the pack's perks do on gear built from Ignitium, Cursium, Manasteel, Elementium, Terrasteel and Gaia Spirit: the
 * powers of those metals' own tools and armor, which the pack no longer makes because gear is built from parts. The
 * numbers are those of L_Ender's Cataclysm and Botania. {@link GearTraits} lists the perks; the metals get them in the
 * pack's data. Effects and items of the other mods are looked up by id, so a missing mod only leaves its powers out.
 */
public final class GearPowers {
    private static final ResourceKey<LootTable> HEADS = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath("botania", "elementium_axe_beheading"));
    private static final TagKey<EntityType<?>> LAVA_MONSTERS = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath("cataclysm", "lava_monster"));

    private static final int BRAND_REACH = 16;
    private static final int BRAND_TICKS = 160;
    private static final int BRAND_WAIT = 300;
    private static final int VISION_REACH = 24;
    private static final int VISION_TICKS = 160;
    private static final int VISION_WAIT = 200;
    private static final int STEP_WAIT = 200;

    private static boolean botania;
    private static boolean columnFalling;

    private GearPowers() {
    }

    public static void register(IEventBus modBus) {
        if (!ModList.get().isLoaded("silentgear")) {
            return;
        }
        botania = ModList.get().isLoaded("botania");
        GearNetwork.register(modBus);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BlockEvent.BreakEvent.class, GearPowers::onBreak);
        NeoForge.EVENT_BUS.addListener(UseItemOnBlockEvent.class, GearPowers::onUseOnBlock);
        NeoForge.EVENT_BUS.addListener(BlockEvent.BlockToolModificationEvent.class, GearPowers::onTill);
        NeoForge.EVENT_BUS.addListener(LivingDropsEvent.class, GearPowers::onDrops);
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, GearPowers::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(LivingDamageEvent.Post.class, GearPowers::onDamaged);
        NeoForge.EVENT_BUS.addListener(LivingIncomingDamageEvent.class, GearPowers::onAttacked);
        NeoForge.EVENT_BUS.addListener(LivingDeathEvent.class, GearPowers::onDeath);
        NeoForge.EVENT_BUS.addListener(LivingFallEvent.class, GearPowers::onFall);
        NeoForge.EVENT_BUS.addListener(LivingChangeTargetEvent.class, GearPowers::onTarget);
        if (botania) {
            BotaniaPowers.register();
        }
    }

    // ------------------------------------------------------------------ tools

    private static void onBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled()
                || !(event.getPlayer() instanceof ServerPlayer player)
                || !(event.getLevel() instanceof ServerLevel level)
                || !botania) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        BlockState state = event.getState();
        if (state.is(BlockTags.LOGS) && !player.isShiftKeyDown()) {
            if (GearTraits.has(tool, GearTraits.TERRA_FELLING)) {
                BotaniaPowers.fell(level, player, tool, event.getPos(), false);
            } else if (GearTraits.has(tool, GearTraits.GAIA_FELLING)) {
                BotaniaPowers.fell(level, player, tool, event.getPos(), true);
            }
        } else if (state.getBlock() instanceof FallingBlock
                && !columnFalling
                && GearTraits.has(tool, GearTraits.SANDFALL)
                && tool.isCorrectToolForDrops(state)) {
            columnFalling = true;
            try {
                BotaniaPowers.column(level, player, tool, event.getPos(), state);
            } finally {
                columnFalling = false;
            }
        }
    }

    /**
     * Manasteel: a pickaxe places a torch and an axe a sapling from the inventory, where the block itself did nothing.
     */
    private static void onUseOnBlock(UseItemOnBlockEvent event) {
        Player player = event.getPlayer();
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK
                || player == null
                || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        ItemStack tool = event.getItemStack();
        boolean torch = GearTraits.has(tool, GearTraits.TORCH_BEARER);
        if (!torch && !GearTraits.has(tool, GearTraits.SAPLING_BEARER)
                || player.getOffhandItem().getItem() instanceof BlockItem) {
            return;
        }
        UseOnContext context = event.getUseOnContext();
        BlockHitResult hit = new BlockHitResult(
                context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack carried = player.getInventory().getItem(i);
            if (carried.isEmpty()
                    || !(torch
                            ? isTorch(carried)
                            : carried.is(ItemTags.SAPLINGS) && carried.getItem() instanceof BlockItem)) {
                continue;
            }
            int count = carried.getCount();
            InteractionResult placed =
                    carried.useOn(new UseOnContext(event.getLevel(), player, event.getHand(), carried, hit));
            if (placed.consumesAction()) {
                if (player.hasInfiniteMaterials()) {
                    carried.setCount(count);
                }
                event.cancelWithResult(ItemInteractionResult.sidedSuccess(event.getLevel().isClientSide));
                return;
            }
        }
    }

    private static boolean isTorch(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item
                && item.getBlock() instanceof BaseTorchBlock
                && !(item.getBlock() instanceof RedstoneTorchBlock);
    }

    /** Elementium: farmland from its hoe is wet from the start. */
    private static void onTill(BlockEvent.BlockToolModificationEvent event) {
        if (event.isSimulated()
                || event.getItemAbility() != ItemAbilities.HOE_TILL
                || !(event.getLevel() instanceof ServerLevel level)
                || !GearTraits.has(event.getHeldItemStack(), GearTraits.WATERING)) {
            return;
        }
        BlockPos pos = event.getPos().immutable();
        level.getServer().tell(new TickTask(level.getServer().getTickCount(), () -> {
            BlockState now = level.getBlockState(pos);
            if (now.hasProperty(FarmBlock.MOISTURE)) {
                level.setBlockAndUpdate(pos, now.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE));
            }
        }));
    }

    /**
     * Elementium: an axe takes heads at Botania's chances. Its table asks for its own axe in hand, so it gets one while
     * it rolls.
     */
    private static void onDrops(LivingDropsEvent event) {
        if (!botania
                || !(event.getSource().getEntity() instanceof ServerPlayer player)
                || !(event.getEntity().level() instanceof ServerLevel level)) {
            return;
        }
        ItemStack axe = player.getMainHandItem();
        Item own = item("botania", "elementium_axe");
        if (own == Items.AIR || !GearTraits.has(axe, GearTraits.BEHEADING)) {
            return;
        }
        ItemStack stand = new ItemStack(own);
        stand.set(DataComponents.ENCHANTMENTS, axe.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        LivingEntity dead = event.getEntity();
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, dead)
                .withParameter(LootContextParams.ORIGIN, dead.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, event.getSource())
                .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, player)
                .withOptionalParameter(
                        LootContextParams.DIRECT_ATTACKING_ENTITY,
                        event.getSource().getDirectEntity())
                .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player)
                .create(LootContextParamSets.ENTITY);
        int slot = player.getInventory().selected;
        player.getInventory().items.set(slot, stand);
        try {
            for (ItemStack head : level.getServer().reloadableRegistries().getLootTable(HEADS).getRandomItems(params)) {
                event.getDrops().add(new ItemEntity(level, dead.getX(), dead.getY(), dead.getZ(), head));
            }
        } finally {
            player.getInventory().items.set(slot, axe);
        }
    }

    // ------------------------------------------------------------------ armor

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (botania && event.getEntity() instanceof ServerPlayer player && !player.isSpectator()) {
            BotaniaPowers.tick(player);
        }
    }

    private static void onDamaged(LivingDamageEvent.Post event) {
        LivingEntity wearer = event.getEntity();
        if (wearer.level().isClientSide
                || !(event.getSource().getEntity() instanceof LivingEntity attacker)
                || attacker == wearer) {
            return;
        }
        if (GearTraits.wears(wearer, EquipmentSlot.LEGS, GearTraits.FLAME_REFLEX)
                && wearer.getRandom().nextFloat() < 0.5F) {
            effect("cataclysm", "blazing_brand", 100, 0).ifPresent(attacker::addEffect);
            if (!attacker.isOnFire()) {
                attacker.igniteForSeconds(5.0F);
            }
        }
    }

    private static void onAttacked(LivingIncomingDamageEvent event) {
        LivingEntity wearer = event.getEntity();
        DamageSource source = event.getSource();
        if (wearer.level().isClientSide || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || !GearTraits.wears(wearer, EquipmentSlot.LEGS, GearTraits.GHOST_DODGE)) {
            return;
        }
        if (wearer.getRandom().nextFloat() < (source.is(DamageTypeTags.IS_PROJECTILE) ? 0.15F : 0.08F)) {
            event.setCanceled(true);
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        LivingEntity wearer = event.getEntity();
        if (event.isCanceled()
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || !(wearer.level() instanceof ServerLevel level)
                || !GearTraits.wears(wearer, EquipmentSlot.CHEST, GearTraits.UNDEAD_REVIVE)) {
            return;
        }
        Holder<MobEffect> ghost = holder("cataclysm", "ghost_form");
        Holder<MobEffect> sick = holder("cataclysm", "ghost_sickness");
        if (ghost == null || sick == null || wearer.hasEffect(ghost) || wearer.hasEffect(sick)) {
            return;
        }
        event.setCanceled(true);
        wearer.setHealth(5.0F);
        wearer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0));
        wearer.addEffect(new MobEffectInstance(ghost, 100, 0, false, true, true));
        level.playSound(
                null,
                wearer.getX(),
                wearer.getY(),
                wearer.getZ(),
                SoundEvents.TOTEM_USE,
                wearer.getSoundSource(),
                1.25F,
                1.0F);
        if (BuiltInRegistries.PARTICLE_TYPE.get(ResourceLocation.fromNamespaceAndPath("cataclysm", "cursed_algiz"))
                instanceof SimpleParticleType rune) {
            level.sendParticles(rune, wearer.getX(), wearer.getY() + 3.0, wearer.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    private static void onFall(LivingFallEvent event) {
        if (GearTraits.wears(event.getEntity(), EquipmentSlot.FEET, GearTraits.GHOST_STEP)) {
            event.setDistance(event.getDistance() * 0.3F);
        }
    }

    /** Ignitium: the monsters of the lava leave the wearer of its helmet alone until he hits them. */
    private static void onTarget(LivingChangeTargetEvent event) {
        LivingEntity target = event.getNewAboutToBeSetTarget();
        if (target != null
                && event.getEntity().getType().is(LAVA_MONSTERS)
                && event.getEntity().getLastHurtByMob() != target
                && GearTraits.wears(target, EquipmentSlot.HEAD, GearTraits.GAZE_OF_HEAT)) {
            event.setCanceled(true);
        }
    }

    /** The helmet key of Cataclysm: brands or shows what is around. */
    static void helmetKey(ServerPlayer player) {
        if (GearTraits.wears(player, EquipmentSlot.HEAD, GearTraits.GAZE_OF_HEAT)) {
            Item wait = item("cataclysm", "ignitium_helmet");
            Holder<MobEffect> brand = holder("cataclysm", "blazing_brand");
            if (brand == null || player.getCooldowns().isOnCooldown(wait)) {
                return;
            }
            boolean any = false;
            for (LivingEntity foe : player.level()
                    .getEntitiesOfClass(
                            LivingEntity.class, player.getBoundingBox().inflate(BRAND_REACH), e -> isFoe(player, e))) {
                MobEffectInstance now = foe.getEffect(brand);
                int level = now == null ? 0 : Math.min(2, now.getAmplifier() + 1);
                if (now != null) {
                    foe.removeEffect(brand);
                }
                any |= foe.addEffect(new MobEffectInstance(brand, BRAND_TICKS, level, true, true, true));
            }
            if (any) {
                player.getCooldowns().addCooldown(wait, BRAND_WAIT);
                player.level()
                        .playSound(
                                null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.7F, 0.8F);
            }
        } else if (GearTraits.wears(player, EquipmentSlot.HEAD, GearTraits.GHOST_VISION)) {
            Item wait = item("cataclysm", "cursium_helmet");
            if (player.getCooldowns().isOnCooldown(wait)) {
                return;
            }
            boolean any = false;
            for (LivingEntity living : player.level()
                    .getEntitiesOfClass(
                            LivingEntity.class,
                            player.getBoundingBox().inflate(VISION_REACH),
                            e -> e != player && !e.isSpectator())) {
                any |= living.addEffect(new MobEffectInstance(MobEffects.GLOWING, VISION_TICKS));
            }
            if (any) {
                player.getCooldowns().addCooldown(wait, VISION_WAIT);
            }
        }
    }

    /** The boots key of Cataclysm: a leap backwards. */
    static void bootsKey(ServerPlayer player) {
        Item wait = item("cataclysm", "cursium_boots");
        if (!player.onGround()
                || player.getCooldowns().isOnCooldown(wait)
                || !GearTraits.wears(player, EquipmentSlot.FEET, GearTraits.GHOST_STEP)) {
            return;
        }
        Vec3 back = Vec3.directionFromRotation(0.0F, player.getYRot()).scale(-1.8);
        player.setDeltaMovement(player.getDeltaMovement().x + back.x, 0.4, player.getDeltaMovement().z + back.z);
        player.hurtMarked = true;
        player.getCooldowns().addCooldown(wait, STEP_WAIT);
    }

    /** Monsters, and whoever is after the player. Not villagers, pets, livestock or other players. */
    private static boolean isFoe(Player player, LivingEntity living) {
        return living != player
                && !(living instanceof Player)
                && (living instanceof Enemy || living instanceof Mob mob && mob.getTarget() == player);
    }

    // ------------------------------------------------------------------ lookups

    static Item item(String mod, String name) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(mod, name));
    }

    private static Holder<MobEffect> holder(String mod, String name) {
        return BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath(mod, name)).orElse(null);
    }

    private static Optional<MobEffectInstance> effect(String mod, String name, int ticks, int level) {
        return Optional.ofNullable(holder(mod, name))
                .map(h -> new MobEffectInstance(h, ticks, level, false, false, true));
    }
}
