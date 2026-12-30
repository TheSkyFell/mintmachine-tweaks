package com.mintmachine.tweaks.bosses;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mintmachine.tweaks.PackTweaks;
import com.mintmachine.tweaks.bosses.ArenaBook.Arena;
import com.mintmachine.tweaks.bosses.ArenaBook.Kept;
import com.mintmachine.tweaks.bosses.ArenaBook.State;
import com.mintmachine.tweaks.bosses.ArenaRules.Kind;
import com.mintmachine.tweaks.bosses.ArenaRules.Rule;
import com.mintmachine.tweaks.mixin.TextDisplayInvoker;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Bosses with an arena come back there some time after they die (24 hours of server time, {@link ArenaConfig}), with a
 * countdown floating over the arena. No item is needed. Which bosses, and how each returns, is data: {@link
 * ArenaRules}.
 * <p>
 * An arena is a boss plus the structure it stands in, so a boss called anywhere else (spawn egg, command, ritual)
 * starts no clock. Events can come from other threads (Tessellate ticks regions on workers), so they only queue work;
 * everything that touches the records or the world runs at the end of the server's tick.
 */
public final class BossArenas {
    /** On a boss: the key of its arena. */
    private static final String ARENA = "mintmachine_boss_arena";
    /** On the countdown, so one saved with its chunk is dropped when the chunk loads again. */
    private static final String COUNTDOWN_TAG = "mintmachine_boss_countdown";
    private static final FileToIdConverter FILES = FileToIdConverter.json("mintmachine_tweaks/boss_arenas");
    private static final TagKey<Item> RETIRED = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, "retired_boss_items"));
    /** How far outside its structure a boss may first appear (the Night Lich does, by up to 30 blocks). */
    private static final int NEAR = 40;
    private static final int ONE_ROOM = 5;

    private static volatile Map<String, Rule> rules = Map.of();
    private static volatile Set<ResourceLocation> structures = Set.of();
    private static final Queue<Runnable> WORK = new ConcurrentLinkedQueue<>();
    private static final Set<String> COMPLAINED = new HashSet<>();

    private BossArenas() {
    }

    public static void register(ModContainer container) {
        ArenaConfig.register(container);
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> event
                .addListener((ResourceManagerReloadListener) BossArenas::read));
        NeoForge.EVENT_BUS.addListener(BossArenas::onJoin);
        NeoForge.EVENT_BUS.addListener(BossArenas::onLeave);
        NeoForge.EVENT_BUS.addListener(BossArenas::onChunk);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, BossArenas::onUse);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, BossArenas::onUseItem);
        NeoForge.EVENT_BUS.addListener(BossArenas::onTick);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> ArenaCommand.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> WORK.clear());
    }

    private static void read(ResourceManager resources) {
        Map<String, JsonObject> files = new TreeMap<>();
        for (Map.Entry<ResourceLocation, Resource> file : FILES.listMatchingResources(resources).entrySet()) {
            try (Reader reader = file.getValue().openAsReader()) {
                files.put(file.getKey().toString(), JsonParser.parseReader(reader).getAsJsonObject());
            } catch (Exception e) {
                PackTweaks.LOG.error("Pack Tweaks: couldn't read boss arena file {}: {}", file.getKey(), e.toString());
            }
        }
        Map<String, Rule> found = new HashMap<>();
        Set<ResourceLocation> places = new HashSet<>();
        ArenaRules.merge(files).forEach((boss, json) -> {
            try {
                ResourceLocation id = ResourceLocation.parse(boss);
                Rule rule = BuiltInRegistries.ENTITY_TYPE.containsKey(id) ? ArenaRules.parse(json) : null;
                if (rule != null) {
                    found.put(boss, rule);
                    rule.structures().forEach(s -> places.add(ResourceLocation.parse(s)));
                }
            } catch (RuntimeException e) {
                PackTweaks.LOG.error("Pack Tweaks: boss arena rule for {} is wrong: {}", boss, e.toString());
            }
        });
        rules = Map.copyOf(found);
        structures = Set.copyOf(places);
        PackTweaks.LOG.info("Pack Tweaks: {} bosses return to their arenas", found.size());
    }

    private static String id(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }

    // Events: only queue

    private static void onJoin(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (entity instanceof Display.TextDisplay
                && event.loadedFromDisk()
                && entity.getTags().contains(COUNTDOWN_TAG)) {
            event.setCanceled(true);
            return;
        }
        if (entity instanceof LivingEntity living && !rules.isEmpty() && rules.containsKey(id(entity))
                && !living.isDeadOrDying()) {
            ServerLevel level = (ServerLevel) event.getLevel();
            WORK.add(() -> seen(level, living));
        }
    }

    private static void onLeave(EntityLeaveLevelEvent event) {
        Entity entity = event.getEntity();
        Entity.RemovalReason reason = entity.getRemovalReason();
        if (event.getLevel() instanceof ServerLevel level && reason != null && reason.shouldDestroy()
                && entity.getPersistentData().contains(ARENA)) {
            String key = entity.getPersistentData().getString(ARENA);
            WORK.add(() -> gone(level, entity, key));
        }
    }

    private static void onChunk(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk
                && !chunk.getAllReferences().isEmpty() && !structures.isEmpty()) {
            Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
            for (Structure structure : chunk.getAllReferences().keySet()) {
                if (structures.contains(registry.getKey(structure))) {
                    ChunkPos pos = chunk.getPos();
                    WORK.add(() -> scan(level, pos));
                    return;
                }
            }
        }
    }

    /** An item that used to bring bosses back does nothing while the clocks do. */
    private static void onUseItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel() instanceof ServerLevel && ArenaConfig.ENABLED.get() && event.getItemStack().is(RETIRED)) {
            event.getEntity()
                    .displayClientMessage(
                            Component.translatable("message.mintmachine_tweaks.boss_arena.retired"), true);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    private static void onUse(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !ArenaConfig.ENABLED.get()) {
            return;
        }
        Block block = level.getBlockState(event.getPos()).getBlock();
        String name = BuiltInRegistries.BLOCK.getKey(block).toString();
        for (Map.Entry<String, Rule> e : rules.entrySet()) {
            if (e.getValue().kind() == Kind.ALTAR && e.getValue().blocks().contains(name)) {
                useAltar(event, level, e.getKey(), e.getValue());
                if (event.isCanceled()) {
                    return;
                }
            }
        }
        if (event.getItemStack().is(RETIRED)) {
            refuse(event, Component.translatable("message.mintmachine_tweaks.boss_arena.retired"));
        }
    }

    private static void useAltar(PlayerInteractEvent.RightClickBlock event, ServerLevel level, String boss, Rule rule) {
        Player player = event.getEntity();
        Arena arena = nearest(level, event.getPos(), boss, 12.0);
        if (arena == null) {
            return; // not in an arena: a block someone placed
        }
        if (arena.state == State.WAITING) {
            refuse(event, Component.translatable("message.mintmachine_tweaks.boss_arena.waiting", name(boss),
                    ArenaRules.clock(arena.due - now(level))));
            return;
        }
        if (rule.offering().isEmpty()) {
            return; // the block itself calls the boss
        }
        if (event.getHand() == InteractionHand.MAIN_HAND && !player.isSecondaryUseActive()) {
            if (level.getDifficulty() == Difficulty.PEACEFUL) {
                refuse(event, Component.translatable("message.mintmachine_tweaks.boss_arena.peaceful"));
                return;
            }
            if (arena.state == State.READY && !(player instanceof FakePlayer)
                    && offer(level, event.getPos(), rule)) {
                arena.state = State.OPEN;
                clearText(arena);
                ArenaBook.get(level.getServer()).setDirty();
            }
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static void refuse(PlayerInteractEvent.RightClickBlock event, Component why) {
        event.getEntity().displayClientMessage(why, true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
    }

    /** Puts the mod's own offering on its altar, so the altar plays its own scene and calls the boss itself. */
    private static boolean offer(ServerLevel level, BlockPos pos, Rule rule) {
        BlockEntity altar = level.getBlockEntity(pos);
        ItemStack offering = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(rule.offering())));
        if (altar == null || offering.isEmpty()) {
            return false;
        }
        CompoundTag tag = altar.saveWithoutMetadata(level.registryAccess());
        ContainerHelper.saveAllItems(tag, NonNullList.of(ItemStack.EMPTY, offering),
                level.registryAccess());
        altar.loadWithComponents(tag, level.registryAccess());
        altar.setChanged();
        BlockState state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
        return true;
    }

    // Work on the server thread

    private static void onTick(ServerTickEvent.Post event) {
        for (Runnable work = WORK.poll(); work != null; work = WORK.poll()) {
            try {
                work.run();
            } catch (RuntimeException e) {
                complain("work", e);
            }
        }
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 0 || rules.isEmpty() || !ArenaConfig.ENABLED.get()) {
            return;
        }
        ArenaBook book = ArenaBook.get(server);
        for (Arena arena : List.copyOf(book.arenas.values())) {
            if (arena.state != State.OPEN) {
                try {
                    update(server, book, arena);
                } catch (RuntimeException e) {
                    complain(arena.key(), e);
                }
            }
        }
    }

    private static void complain(String what, RuntimeException e) {
        if (COMPLAINED.add(what + e.getClass())) {
            PackTweaks.LOG.error("Pack Tweaks: boss arenas, {}", what, e);
        }
    }

    static long now(ServerLevel level) {
        return level.getServer().overworld().getGameTime();
    }

    static Component name(String boss) {
        return BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(boss)).getDescription();
    }

    /** A boss is in the world: link it to its arena, and remember how it was before anyone fought it. */
    private static void seen(ServerLevel level, LivingEntity boss) {
        String id = id(boss);
        Rule rule = rules.get(id);
        if (rule == null || boss.isRemoved() || boss.level() != level) {
            return;
        }
        ArenaBook book = ArenaBook.get(level.getServer());
        Arena arena = book.arenas.get(boss.getPersistentData().getString(ARENA));
        if (arena == null) {
            Found found = find(level, boss.blockPosition(), rule, NEAR);
            if (found == null) {
                return;
            }
            arena = arena(book, level, id, found, home(boss), rule);
            boss.getPersistentData().putString(ARENA, arena.key());
            strengthen(boss, rule);
        }
        if (arena.snapshot == null && rule.kind() == Kind.ENTITY && boss.getHealth() >= boss.getMaxHealth()
                && !(boss instanceof Mob mob && mob.getTarget() != null)) {
            arena.home = boss.blockPosition();
            arena.yaw = boss.getYRot();
            CompoundTag tag = boss.saveWithoutId(new CompoundTag());
            for (String unwanted : List.of(
                    "UUID",
                    "Motion",
                    "active_effects",
                    "HurtTime",
                    "HurtByTimestamp",
                    "Passengers",
                    "leash",
                    "FallDistance",
                    "Fire",
                    "Air")) {
                tag.remove(unwanted);
            }
            tag.getCompound("NeoForgeData").remove(ARENA);
            arena.snapshot = tag;
        }
        if (arena.state != State.OPEN) {
            arena.state = State.OPEN;
            clearText(arena);
        }
        book.setDirty();
    }

    private static void strengthen(LivingEntity boss, Rule rule) {
        boolean fresh = boss.getHealth() >= boss.getMaxHealth();
        rule.attributes().forEach((name, value) -> BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(name))
                .map(boss::getAttribute).ifPresent(a -> a.setBaseValue(value)));
        if (fresh && !rule.attributes().isEmpty()) {
            boss.setHealth(boss.getMaxHealth());
        }
    }

    /** Where a Twilight Forest boss came from (its spawner); otherwise where the boss is. */
    private static BlockPos home(LivingEntity boss) {
        try {
            if (boss.getClass().getMethod("getRestrictionPoint").invoke(boss) instanceof GlobalPos point) {
                return point.pos();
            }
        } catch (ReflectiveOperationException e) {
            // not one of the Twilight Forest's
        }
        return boss.blockPosition();
    }

    /**
     * The record for this boss in this structure. A boss that simply stands there has one of its own when it stands
     * more than {@link #ONE_ROOM} blocks from any other of its kind.
     */
    private static Arena arena(ArenaBook book, ServerLevel level, String boss, Found found, BlockPos home, Rule rule) {
        ResourceLocation dimension = level.dimension().location();
        long start = found.start().getChunkPos().toLong();
        // A dungeon with a treasure chest has one boss, and the chest belongs to it
        boolean several = rule.kind() == Kind.ENTITY && rule.blocks().isEmpty();
        if (several) {
            for (Arena arena : book.arenas.values()) {
                if (arena.boss.equals(boss) && arena.start == start && arena.structure.equals(found.structure())
                        && arena.dimension.equals(dimension) && arena.home.closerThan(home, ONE_ROOM)) {
                    return arena;
                }
            }
        }
        String place = several ? home.toShortString() : "";
        return book.arenas.computeIfAbsent(ArenaBook.key(boss, dimension, found.structure(), start, place),
                k -> new Arena(boss, dimension, found.structure(), start, place, home));
    }

    /** A boss left the world for good: start the clock, unless others of its kind still fight there. */
    private static void gone(ServerLevel level, Entity boss, String key) {
        ArenaBook book = ArenaBook.get(level.getServer());
        Arena arena = book.arenas.get(key);
        Rule rule = arena == null ? null : rules.get(arena.boss);
        if (rule == null || arena.state != State.OPEN) {
            return;
        }
        for (Entity other : level.getEntities(boss.getType(), new AABB(arena.home).inflate(128.0), Entity::isAlive)) {
            if (other != boss && other.getPersistentData().getString(ARENA).equals(key)) {
                return;
            }
        }
        boolean died = ((LivingEntity) boss).isDeadOrDying();
        StructureStart start = start(level, arena);
        if (!died && start != null && conquered(start) != null) {
            return; // a Twilight Forest boss that went back into its spawner
        }
        if (!died && level.getDifficulty() == Difficulty.PEACEFUL) {
            arena.state = State.READY;
        } else {
            double hours = ArenaConfig.hours(arena.boss, rule);
            if (hours <= 0.0) {
                return;
            }
            arena.state = State.WAITING;
            arena.due = now(level) + Math.round(hours * 72000.0);
        }
        book.setDirty();
    }

    /** Looks through a chunk of an arena for the blocks its rule names. */
    private static void scan(ServerLevel level, ChunkPos pos) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x, pos.z);
        if (chunk == null) {
            return;
        }
        ArenaBook book = ArenaBook.get(level.getServer());
        for (Map.Entry<String, Rule> e : rules.entrySet()) {
            Rule rule = e.getValue();
            if (rule.blocks().isEmpty() && rule.leftover().isEmpty()) {
                continue;
            }
            Set<Block> wanted = new HashSet<>();
            Stream.concat(rule.blocks().stream(), rule.leftover().stream()).forEach(b -> BuiltInRegistries.BLOCK
                    .getOptional(ResourceLocation.parse(b))
                    .ifPresent(wanted::add));
            for (int i = 0; i < chunk.getSectionsCount(); i++) {
                LevelChunkSection section = chunk.getSection(i);
                if (section.hasOnlyAir() || !section.maybeHas(s -> wanted.contains(s.getBlock()))) {
                    continue;
                }
                int bottom = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
                for (BlockPos at : BlockPos.betweenClosed(pos.getMinBlockX(), bottom, pos.getMinBlockZ(),
                        pos.getMaxBlockX(), bottom + 15, pos.getMaxBlockZ())) {
                    BlockState state = chunk.getBlockState(at);
                    if (wanted.contains(state.getBlock())) {
                        keep(level, book, e.getKey(), rule, at.immutable(), state);
                    }
                }
            }
        }
    }

    private static void keep(
            ServerLevel level, ArenaBook book, String boss, Rule rule, BlockPos pos, BlockState state) {
        Found found = find(level, pos, rule, 0);
        if (found == null) {
            return;
        }
        int before = book.arenas.size();
        Arena arena = arena(book, level, boss, found, pos, rule);
        if (rule.leftover().contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())) {
            if (ArenaConfig.ENABLED.get()) {
                level.removeBlock(pos, false);
                if (arena.state == State.OPEN) {
                    arena.home = pos;
                    setClock(level, arena, Math.round(ArenaConfig.hours(boss, rule) * 72000.0));
                }
            }
            return;
        }
        if (rule.kind() == Kind.ALTAR) {
            if (book.arenas.size() > before) {
                // Never fought: the altar is ready from the start, since the item for it can't be made
                arena.state = rule.offering().isEmpty() ? State.OPEN : State.READY;
                book.setDirty();
            }
            return;
        }
        if (arena.kept.stream().noneMatch(k -> k.pos().equals(pos))) {
            BlockEntity entity = level.getBlockEntity(pos);
            arena.kept.add(new Kept(pos, NbtUtils.writeBlockState(state),
                    entity == null ? null : entity.saveWithoutMetadata(level.registryAccess())));
            book.setDirty();
        }
    }

    // The clock

    private static void update(MinecraftServer server, ArenaBook book, Arena arena) {
        ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, arena.dimension));
        Rule rule = rules.get(arena.boss);
        if (level == null || rule == null) {
            return;
        }
        long now = now(level);
        if (arena.state == State.WAITING && now >= arena.due) {
            arena.state = State.READY;
            book.setDirty();
        }
        if (!level.isPositionEntityTicking(arena.home)) {
            arena.text = null;
            arena.warnUntil = 0L;
            return;
        }
        if (arena.state == State.READY && rule.kind() != Kind.ALTAR) {
            wake(level, book, arena, rule, now);
        } else if (arena.state == State.READY && rule.offering().isEmpty()) {
            arena.state = State.OPEN; // a block that calls the boss by itself is free again
            clearText(arena);
            book.setDirty();
        }
        show(level, arena, rule, now);
    }

    private static void wake(ServerLevel level, ArenaBook book, Arena arena, Rule rule, long now) {
        StructureStart plan = rule.kind() == Kind.REBUILD ? start(level, arena) : null;
        boolean near = level.getDifficulty() != Difficulty.PEACEFUL
                && (plan != null ? !level.getEntitiesOfClass(ServerPlayer.class, AABB.of(plan.getBoundingBox())
                        .inflate(ArenaConfig.WAKE_RANGE.get()), p -> p.isAlive() && !p.isSpectator()).isEmpty()
                        : player(level, arena.home, ArenaConfig.WAKE_RANGE.get()) != null);
        if (!near) {
            arena.warnUntil = 0L;
            return;
        }
        if (arena.warnUntil == 0L) {
            arena.warnUntil = now + ArenaConfig.WARNING.get() * 20L;
        }
        if (now < arena.warnUntil) {
            return;
        }
        if (rule.kind() == Kind.REBUILD) {
            StructureStart start = plan;
            if (start == null) {
                return;
            }
            AABB box = AABB.of(start.getBoundingBox()).inflate(2.0);
            if (!level.getEntitiesOfClass(ServerPlayer.class, box, p -> !p.isSpectator())
                            .isEmpty()
                    || !loaded(level, start)) {
                return; // nobody may be inside the walls
            }
            long began = System.nanoTime();
            build(level, start);
            PackTweaks.LOG.info("Pack Tweaks: rebuilt {} at {} in {} ms", arena.structure, arena.home.toShortString(),
                    (System.nanoTime() - began) / 1000000L);
        } else if (rule.kind() == Kind.BLOCKS && !arena.kept.isEmpty()) {
            restore(level, arena, rule);
        } else if (!spawn(level, arena, rule)) {
            return;
        }
        arena.state = State.OPEN;
        arena.warnUntil = 0L;
        clearText(arena);
        book.setDirty();
    }

    private static ServerPlayer player(ServerLevel level, BlockPos pos, double range) {
        for (ServerPlayer player : level.players()) {
            if (player.isAlive()
                    && !player.isSpectator()
                    && player.distanceToSqr(Vec3.atCenterOf(pos)) <= range * range) {
                return player;
            }
        }
        return null;
    }

    private static boolean spawn(ServerLevel level, Arena arena, Rule rule) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(arena.boss));
        Entity boss = type.create(level);
        if (boss == null) {
            return false;
        }
        if (arena.snapshot != null || !rule.nbt().isEmpty()) {
            CompoundTag tag = arena.snapshot == null ? boss.saveWithoutId(new CompoundTag()) : arena.snapshot.copy();
            if (!rule.nbt().isEmpty()) {
                try {
                    tag.merge(TagParser.parseTag(rule.nbt()));
                } catch (CommandSyntaxException e) {
                    throw new IllegalStateException("nbt for " + arena.boss, e);
                }
            }
            boss.load(tag);
            boss.setUUID(UUID.randomUUID());
        }
        boss.moveTo(arena.home.getX() + 0.5, arena.home.getY(), arena.home.getZ() + 0.5, arena.yaw, 0.0F);
        if (boss instanceof Mob mob && arena.snapshot == null) {
            EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(arena.home),
                    MobSpawnType.STRUCTURE, null);
        }
        if (boss instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
        if (boss instanceof LivingEntity living) {
            living.setHealth(living.getMaxHealth());
        }
        boss.getPersistentData().putString(ARENA, arena.key());
        if (!level.addFreshEntity(boss)) {
            return false;
        }
        HolderLookup.RegistryLookup<Block> blocks = level.registryAccess().lookupOrThrow(Registries.BLOCK);
        for (Kept kept : arena.kept) {
            BlockState before = NbtUtils.readBlockState(blocks, kept.state());
            if (kept.entity() != null && level.getBlockState(kept.pos()).is(before.getBlock())
                    && level.getBlockEntity(kept.pos()) instanceof Container chest && empty(chest)) {
                BlockEntity entity = level.getBlockEntity(kept.pos());
                CompoundTag tag = kept.entity().copy();
                if (!rule.loot().isEmpty()) {
                    tag.remove("Items");
                    tag.putString("LootTable", rule.loot());
                }
                entity.loadWithComponents(tag, level.registryAccess());
                entity.setChanged();
                level.sendBlockUpdated(kept.pos(), before, before, Block.UPDATE_ALL);
            }
        }
        return true;
    }

    /** Opened and emptied; asking a chest nobody opened would roll its loot. */
    private static boolean empty(Container chest) {
        return !(chest instanceof RandomizableContainer full && full.getLootTable() != null)
                && chest.isEmpty();
    }

    private static void restore(ServerLevel level, Arena arena, Rule rule) {
        HolderLookup.RegistryLookup<Block> blocks = level.registryAccess().lookupOrThrow(Registries.BLOCK);
        if (!rule.clear().isEmpty()) {
            Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(rule.clear()));
            for (Kept kept : arena.kept) {
                for (BlockPos at : BlockPos.betweenClosed(kept.pos().offset(-5, 0, -5), kept.pos().offset(5, 16, 5))) {
                    if (level.getBlockState(at).is(block)) {
                        level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        StructureStart start = start(level, arena);
        if (start != null) {
            setNotConquered(start, level);
        }
        for (Kept kept : arena.kept) {
            level.setBlockAndUpdate(kept.pos(), NbtUtils.readBlockState(blocks, kept.state()));
            BlockEntity entity = kept.entity() == null ? null : level.getBlockEntity(kept.pos());
            if (entity != null) {
                entity.loadWithComponents(kept.entity().copy(), level.registryAccess());
                entity.setChanged();
            }
        }
    }

    private static boolean loaded(ServerLevel level, StructureStart start) {
        BoundingBox box = start.getBoundingBox();
        return ChunkPos.rangeClosed(
                        new ChunkPos(
                                SectionPos.blockToSectionCoord(box.minX()), SectionPos.blockToSectionCoord(box.minZ())),
                        new ChunkPos(
                                SectionPos.blockToSectionCoord(box.maxX()), SectionPos.blockToSectionCoord(box.maxZ())))
                .allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null);
    }

    /** Builds the structure again from its saved plan, as {@code /place structure} does. */
    private static void build(ServerLevel level, StructureStart start) {
        BoundingBox box = start.getBoundingBox();
        ChunkPos.rangeClosed(
                        new ChunkPos(
                                SectionPos.blockToSectionCoord(box.minX()), SectionPos.blockToSectionCoord(box.minZ())),
                        new ChunkPos(
                                SectionPos.blockToSectionCoord(box.maxX()), SectionPos.blockToSectionCoord(box.maxZ())))
                .forEach(c -> start.placeInChunk(
                        level,
                        level.structureManager(),
                        level.getChunkSource().getGenerator(),
                        level.getRandom(),
                        new BoundingBox(
                                c.getMinBlockX(),
                                level.getMinBuildHeight(),
                                c.getMinBlockZ(),
                                c.getMaxBlockX(),
                                level.getMaxBuildHeight(),
                                c.getMaxBlockZ()),
                        c));
    }

    // The floating text

    private static void show(ServerLevel level, Arena arena, Rule rule, long now) {
        if (arena.state == State.OPEN || !ArenaConfig.COUNTDOWN.get()
                || player(level, arena.home, ArenaConfig.COUNTDOWN_RANGE.get()) == null) {
            clearText(arena);
            return;
        }
        MutableComponent text = name(arena.boss).copy().withStyle(ChatFormatting.GOLD).append("\n");
        if (arena.state == State.WAITING) {
            text.append(line("waiting", ArenaRules.clock(arena.due - now)));
        } else if (rule.kind() == Kind.ALTAR) {
            text.append(line("altar"));
        } else if (arena.warnUntil > now) {
            text.append(line("waiting", ArenaRules.clock(arena.warnUntil - now)).withStyle(ChatFormatting.RED));
        } else if (arena.warnUntil != 0L) {
            text.append(line("step_back"));
        } else {
            text.append(line("ready"));
        }
        if (arena.text == null || arena.text.isRemoved() || arena.text.level() != level) {
            Display.TextDisplay display = EntityType.TEXT_DISPLAY.create(level);
            CompoundTag look = new CompoundTag();
            look.putString("billboard", "center");
            look.putInt("line_width", 400);
            look.putBoolean("shadow", true);
            look.putFloat("view_range", 2.0F);
            try {
                look.put("transformation", TagParser.parseTag("{translation:[0f,0f,0f],left_rotation:[0f,0f,0f,1f],"
                        + "scale:[2.5f,2.5f,2.5f],right_rotation:[0f,0f,0f,1f]}"));
            } catch (CommandSyntaxException e) {
                throw new IllegalStateException(e);
            }
            display.load(look);
            display.addTag(COUNTDOWN_TAG);
            Vec3 at = textPos(arena, rule);
            display.setPos(at);
            level.addFreshEntity(display);
            arena.text = display;
            arena.shown = "";
        }
        String shown = text.getString();
        if (!shown.equals(arena.shown)) {
            ((TextDisplayInvoker) arena.text).mintmachine_tweaks$setText(text);
            arena.shown = shown;
        }
    }

    private static MutableComponent line(String key, Object... args) {
        return Component.translatable("message.mintmachine_tweaks.boss_arena.text." + key, args)
                .withStyle(ChatFormatting.WHITE);
    }

    private static Vec3 textPos(Arena arena, Rule rule) {
        double up = rule.kind() == Kind.ALTAR || rule.kind() == Kind.BLOCKS
                ? 2.5
                : Math.min(
                                6.0,
                                BuiltInRegistries.ENTITY_TYPE
                                        .get(ResourceLocation.parse(arena.boss))
                                        .getHeight())
                        + 1.0;
        return new Vec3(arena.home.getX() + 0.5, arena.home.getY() + up, arena.home.getZ() + 0.5);
    }

    private static void clearText(Arena arena) {
        if (arena.text != null) {
            arena.text.discard();
            arena.text = null;
            arena.shown = "";
        }
    }

    // Structures

    private record Found(ResourceLocation structure, StructureStart start) {
    }

    /** The rule's structure at {@code pos}, or the nearest one within {@code near} blocks. */
    private static Found find(ServerLevel level, BlockPos pos, Rule rule, int near) {
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Found best = null;
        double bestDistance = near + 0.5;
        for (String name : rule.structures()) {
            ResourceLocation id = ResourceLocation.parse(name);
            Structure structure = registry.get(id);
            if (structure == null) {
                continue;
            }
            int chunks = (near + 15) / 16;
            ChunkPos middle = new ChunkPos(pos);
            for (ChunkPos c : ChunkPos.rangeClosed(middle, chunks).toList()) {
                if (level.getChunkSource().getChunkNow(c.x, c.z) == null) {
                    continue;
                }
                for (StructureStart start :
                        level.structureManager().startsForStructure(SectionPos.of(c, 0), structure)) {
                    if (start.isValid()) {
                        double distance = distance(start.getBoundingBox(), pos);
                        if (distance < bestDistance) {
                            bestDistance = distance;
                            best = new Found(id, start);
                        }
                    }
                }
            }
        }
        return best;
    }

    private static double distance(BoundingBox box, BlockPos pos) {
        double x = Math.max(0, Math.max(box.minX() - pos.getX(), pos.getX() - box.maxX()));
        double y = Math.max(0, Math.max(box.minY() - pos.getY(), pos.getY() - box.maxY()));
        double z = Math.max(0, Math.max(box.minZ() - pos.getZ(), pos.getZ() - box.maxZ()));
        return Math.sqrt(x * x + y * y + z * z);
    }

    private static StructureStart start(ServerLevel level, Arena arena) {
        Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(arena.structure);
        StructureStart start = structure == null
                ? null
                : level.getChunk(ChunkPos.getX(arena.start), ChunkPos.getZ(arena.start))
                        .getStartForStructure(structure);
        return start != null && start.isValid() ? start : null;
    }

    /** The Twilight Forest's "conquered" mark on a lair; null for every other structure. */
    private static Boolean conquered(StructureStart start) {
        try {
            return (Boolean) start.getClass().getMethod("isConquered").invoke(start);
        } catch (ReflectiveOperationException | ClassCastException e) {
            return null;
        }
    }

    private static void setNotConquered(StructureStart start, ServerLevel level) {
        if (Boolean.TRUE.equals(conquered(start))) {
            try {
                start.getClass().getMethod("setConquered", boolean.class, LevelAccessor.class)
                        .invoke(start, false, level);
            } catch (ReflectiveOperationException e) {
                PackTweaks.LOG.warn("Pack Tweaks: couldn't reopen {}: {}", start.getStructure(), e.toString());
            }
        }
    }

    // For the command

    static Arena nearest(ServerLevel level, BlockPos pos, String boss, double range) {
        Arena best = null;
        double bestDistance = range * range;
        for (Arena arena : ArenaBook.get(level.getServer()).arenas.values()) {
            double distance = arena.home.distSqr(pos);
            if ((boss == null || arena.boss.equals(boss)) && arena.dimension.equals(level.dimension().location())
                    && distance <= bestDistance) {
                bestDistance = distance;
                best = arena;
            }
        }
        return best;
    }

    static List<Arena> all(MinecraftServer server) {
        return new ArrayList<>(ArenaBook.get(server).arenas.values());
    }

    static void setClock(ServerLevel level, Arena arena, long ticks) {
        arena.state = State.WAITING;
        arena.due = now(level) + ticks;
        ArenaBook.get(level.getServer()).setDirty();
    }
}
