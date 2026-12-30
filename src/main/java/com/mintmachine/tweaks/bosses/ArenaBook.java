package com.mintmachine.tweaks.bosses;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.saveddata.SavedData;

/** Every arena seen so far, saved with the Overworld ({@code data/mintmachine_boss_arenas.dat}). Server thread only. */
final class ArenaBook extends SavedData {
    private static final String NAME = "mintmachine_boss_arenas";
    final Map<String, Arena> arenas = new LinkedHashMap<>();

    enum State {
        /** The arena is as it should be: its boss is there, or waits for what always calls it. */
        OPEN,
        /** The boss is dead and the clock runs. */
        WAITING,
        /** The time is up. */
        READY
    }

    /** A block the arena puts back. */
    record Kept(BlockPos pos, CompoundTag state, CompoundTag entity) {
    }

    static final class Arena {
        final String boss;
        final ResourceLocation dimension;
        final ResourceLocation structure;
        final long start;
        /** Tells apart several bosses of one kind in one structure (the Undergarden's catacombs hold five). */
        final String place;
        BlockPos home;
        float yaw;
        State state = State.OPEN;
        long due;
        /** The boss as it was when it first stood here; null when it was first seen in the middle of a fight. */
        CompoundTag snapshot;
        final List<Kept> kept = new ArrayList<>();
        // Not saved
        long warnUntil;
        Display.TextDisplay text;
        String shown = "";

        Arena(String boss, ResourceLocation dimension, ResourceLocation structure, long start, String place,
                BlockPos home) {
            this.boss = boss;
            this.dimension = dimension;
            this.structure = structure;
            this.start = start;
            this.place = place;
            this.home = home;
        }

        String key() {
            return ArenaBook.key(this.boss, this.dimension, this.structure, this.start, this.place);
        }

        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putString("boss", this.boss);
            tag.putString("dimension", this.dimension.toString());
            tag.putString("structure", this.structure.toString());
            tag.putLong("start", this.start);
            tag.putString("place", this.place);
            tag.putLong("home", this.home.asLong());
            tag.putFloat("yaw", this.yaw);
            tag.putString("state", this.state.name());
            tag.putLong("due", this.due);
            if (this.snapshot != null) {
                tag.put("snapshot", this.snapshot);
            }
            ListTag blocks = new ListTag();
            for (Kept k : this.kept) {
                CompoundTag one = new CompoundTag();
                one.putLong("pos", k.pos().asLong());
                one.put("state", k.state());
                if (k.entity() != null) {
                    one.put("entity", k.entity());
                }
                blocks.add(one);
            }
            tag.put("blocks", blocks);
            return tag;
        }

        private static Arena load(CompoundTag tag) {
            Arena arena = new Arena(tag.getString("boss"), ResourceLocation.parse(tag.getString("dimension")),
                    ResourceLocation.parse(tag.getString("structure")), tag.getLong("start"),
                    tag.getString("place"), BlockPos.of(tag.getLong("home")));
            arena.yaw = tag.getFloat("yaw");
            arena.state = State.valueOf(tag.getString("state"));
            arena.due = tag.getLong("due");
            arena.snapshot = tag.contains("snapshot", Tag.TAG_COMPOUND) ? tag.getCompound("snapshot") : null;
            for (Tag t : tag.getList("blocks", Tag.TAG_COMPOUND)) {
                CompoundTag one = (CompoundTag) t;
                arena.kept.add(new Kept(BlockPos.of(one.getLong("pos")), one.getCompound("state"),
                        one.contains("entity", Tag.TAG_COMPOUND) ? one.getCompound("entity") : null));
            }
            return arena;
        }
    }

    static String key(String boss, ResourceLocation dimension, ResourceLocation structure, long start, String place) {
        return boss + "|" + dimension + "|" + structure + "|" + start + "|" + place;
    }

    static ArenaBook get(MinecraftServer server) {
        return server.overworld()
                .getDataStorage()
                .computeIfAbsent(new Factory<>(ArenaBook::new, ArenaBook::load), NAME);
    }

    private static ArenaBook load(CompoundTag tag, HolderLookup.Provider registries) {
        ArenaBook book = new ArenaBook();
        for (Tag t : tag.getList("arenas", Tag.TAG_COMPOUND)) {
            try {
                Arena arena = Arena.load((CompoundTag) t);
                book.arenas.put(arena.key(), arena);
            } catch (RuntimeException e) {
                PackTweaks.LOG.warn("Pack Tweaks: left out a broken boss arena record: {}", e.toString());
            }
        }
        return book;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        this.arenas.values().forEach(a -> list.add(a.save()));
        tag.put("arenas", list);
        return NbtUtils.addCurrentDataVersion(tag);
    }
}
