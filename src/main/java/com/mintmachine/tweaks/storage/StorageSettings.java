package com.mintmachine.tweaks.storage;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.p3pp3rf1y.sophisticatedstorage.Config;

/** Slots of every metal. A server config, so everyone on a server sees the same numbers. */
public final class StorageSettings {
    private record Slots(ModConfigSpec.IntValue inventory, ModConfigSpec.IntValue upgrades) {}

    private static final Map<StorageMetal, Slots> CHESTS = new EnumMap<>(StorageMetal.class);
    private static final Map<StorageMetal, Slots> BACKPACKS = new EnumMap<>(StorageMetal.class);
    private static final Map<StorageMetal, Config.Server.TankConfig> TANKS = new EnumMap<>(StorageMetal.class);
    /** Upgrade slots first, then the stacks for 1, 2, 3 and 4 kinds of item. */
    private static final Map<StorageMetal, ModConfigSpec.IntValue[]> LIMITED_BARRELS =
            new EnumMap<>(StorageMetal.class);

    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment(
                "Slots of each metal's storage. Lowering slots of storage that is in use can leave items without a"
                        + " slot.");
        for (StorageMetal metal : StorageMetal.values()) {
            builder.push(metal.id());
            // Botania's own config has the slots of Botania's chests, barrels, tanks and backpacks
            CHESTS.put(
                    metal,
                    slots(
                            builder,
                            metal.isBotanias() ? "shulker_box" : "chest_barrel_and_shulker_box",
                            metal.step.slots,
                            metal.step.chestUpgradeSlots));
            builder.push("limited_barrel");
            ModConfigSpec.IntValue[] stacks = new ModConfigSpec.IntValue[metal.step.limitedStacks.length + 1];
            for (int kinds = 1; kinds < stacks.length; kinds++) {
                stacks[kinds] = builder.defineInRange(
                        "stacks_per_slot_with_" + kinds, metal.step.limitedStacks[kinds - 1], 1, 8192);
            }
            stacks[0] = builder.defineInRange("upgrade_slots", metal.step.chestUpgradeSlots, 0, 10);
            builder.pop();
            LIMITED_BARRELS.put(metal, stacks);
            if (metal.isBotanias()) {
                builder.pop();
                continue;
            }
            BACKPACKS.put(metal, slots(builder, "backpack", metal.step.slots, metal.step.backpackUpgradeSlots));
            TANKS.put(
                    metal,
                    new Config.Server.TankConfig(
                            builder,
                            StorageMetal.title(metal.id()) + " Tank",
                            metal.step.tankCapacity,
                            metal.step.chestUpgradeSlots));
            builder.pop();
        }
        SPEC = builder.build();
    }

    private StorageSettings() {}

    private static Slots slots(ModConfigSpec.Builder builder, String name, int inventory, int upgrades) {
        builder.push(name);
        Slots slots = new Slots(
                builder.defineInRange("inventory_slots", inventory, 1, 1000),
                builder.defineInRange("upgrade_slots", upgrades, 0, 10));
        builder.pop();
        return slots;
    }

    /** Before a world is loaded there is no server config yet; the defaults stand in. */
    private static int read(ModConfigSpec.IntValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    static int chestSlots(StorageMetal metal) {
        return read(CHESTS.get(metal).inventory());
    }

    static int chestUpgrades(StorageMetal metal) {
        return read(CHESTS.get(metal).upgrades());
    }

    /** Stacks of each kind of item in a limited barrel that takes this many kinds. */
    static int limitedBarrelStacks(StorageMetal metal, int kinds) {
        return read(LIMITED_BARRELS.get(metal)[kinds]);
    }

    static int limitedBarrelUpgrades(StorageMetal metal) {
        return read(LIMITED_BARRELS.get(metal)[0]);
    }

    static int backpackSlots(StorageMetal metal) {
        return read(BACKPACKS.get(metal).inventory());
    }

    static int backpackUpgrades(StorageMetal metal) {
        return read(BACKPACKS.get(metal).upgrades());
    }

    public static Supplier<Config.Server.TankConfig> tank(StorageMetal metal) {
        return () -> TANKS.get(metal);
    }
}
