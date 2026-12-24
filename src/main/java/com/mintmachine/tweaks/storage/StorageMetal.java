package com.mintmachine.tweaks.storage;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.neoforged.fml.loading.LoadingModList;

/**
 * The metals the pack adds after netherite, in the order of their paths. Tech: Noctite, Martian Steel, Tungsten, Shadow
 * Steel. Boss: Witherite, Cursium, Ignitium. Magic: Botania's Elementium, Terrasteel and Gaia, then Awakened Supremium.
 * <p>
 * Every metal's storage is registered even when the metal's own mod is missing, so taking that mod out of a world never
 * takes chests with it; there are just no recipes for them.
 */
public enum StorageMetal {
    NOCTITE(Step.FIRST, "create_riftborne"),
    MARTIAN_STEEL(Step.SECOND, "northstar"),
    TUNGSTEN(Step.THIRD, "northstar", "createmetallurgy"),
    SHADOW_STEEL(Step.FOURTH, "create"),
    WITHERITE(Step.FIRST, "cataclysm"),
    CURSIUM(Step.SECOND, "cataclysm"),
    IGNITIUM(Step.THIRD, "cataclysm"),
    AWAKENED_SUPREMIUM(Step.FOURTH, "mysticalagriculture");

    /**
     * What the steps after netherite hold; the same on every path. The first three match Botania's Elementium, Terrasteel
     * and Gaia. From the third stack upgrade on a slot holds as much as the game can count, so the fourth step has none.
     */
    enum Step {
        FIRST(380, 7, 9, 256_000, 2_000_000),
        SECOND(480, 8, 10, 384_000, 3_000_000),
        THIRD(595, 10, 10, 512_000, 12_000_000_000.0),
        FOURTH(695, 10, 10, 768_000, 0);

        final int slots;
        final int chestUpgradeSlots;
        final int backpackUpgradeSlots;
        /** In mB, for one block of tank. */
        final int tankCapacity;
        final double stackMultiplier;

        Step(int slots, int chestUpgradeSlots, int backpackUpgradeSlots, int tankCapacity, double stackMultiplier) {
            this.slots = slots;
            this.chestUpgradeSlots = chestUpgradeSlots;
            this.backpackUpgradeSlots = backpackUpgradeSlots;
            this.tankCapacity = tankCapacity;
            this.stackMultiplier = stackMultiplier;
        }
    }

    /** Same blast resistance as netherite and obsidian. */
    static final float BLAST_RESISTANCE = 1200;

    final Step step;
    private final List<String> mods;

    StorageMetal(Step step, String... mods) {
        this.step = step;
        this.mods = List.of(mods);
    }

    /** The start of every id: noctite, noctite_chest, noctite_backpack... */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Whether the metal itself can be had. */
    boolean isObtainable() {
        return mods.stream().anyMatch(mod -> LoadingModList.get().getModFileById(mod) != null);
    }

    boolean hasStackUpgrade() {
        return step.stackMultiplier > 0;
    }

    /** The storage this metal's upgrade item works on. */
    StorageFamily before() {
        return switch (this) {
            case NOCTITE, WITHERITE -> StorageFamily.NETHERITE;
            case AWAKENED_SUPREMIUM -> StorageFamily.GAIA;
            default -> StorageFamily.of(Arrays.asList(values()).get(ordinal() - 1));
        };
    }

    static String title(String id) {
        StringBuilder title = new StringBuilder();
        for (String word : id.split("_")) {
            title.append(title.isEmpty() ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return title.toString();
    }
}
