package com.mintmachine.tweaks.storage;

import java.util.List;
import java.util.Locale;
import net.neoforged.fml.loading.LoadingModList;

/**
 * The metals the pack adds after netherite, in the order of their paths. Tech: Noctite, Martian Steel, Tungsten, Shadow
 * Steel. Boss: Witherite, Cursium, Ignitium. Magic: Botania's Elementium, Terrasteel and Gaia, then Awakened Supremium.
 * Botania makes its own chests, barrels, tanks and backpacks, but no limited barrels or shulker boxes; those are ours.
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
    ELEMENTIUM(Step.FIRST, "botania"),
    TERRASTEEL(Step.SECOND, "botania"),
    GAIA(Step.THIRD, "botania"),
    AWAKENED_SUPREMIUM(Step.FOURTH, "mysticalagriculture");

    /**
     * What the steps after netherite hold; the same on every path. The first three match Botania's Elementium,
     * Terrasteel and Gaia. From the third stack upgrade on a slot holds as much as the game can count, so the fourth
     * step has none.
     */
    enum Step {
        FIRST(380, 7, 9, 256_000, 2_000_000, 460, 230, 145, 115),
        SECOND(480, 8, 10, 384_000, 3_000_000, 580, 290, 180, 145),
        THIRD(595, 10, 10, 512_000, 12_000_000_000.0, 720, 360, 225, 180),
        FOURTH(695, 10, 10, 768_000, 0, 840, 420, 265, 210);

        final int slots;
        final int chestUpgradeSlots;
        final int backpackUpgradeSlots;
        /** In mB, for one block of tank. */
        final int tankCapacity;
        final double stackMultiplier;
        /**
         * Stacks of one kind of item in a limited barrel for 1, 2, 3 and 4 kinds; grown from netherite as the chests
         * are.
         */
        final int[] limitedStacks;

        Step(
                int slots,
                int chestUpgradeSlots,
                int backpackUpgradeSlots,
                int tankCapacity,
                double stackMultiplier,
                int... limitedStacks) {
            this.slots = slots;
            this.chestUpgradeSlots = chestUpgradeSlots;
            this.backpackUpgradeSlots = backpackUpgradeSlots;
            this.tankCapacity = tankCapacity;
            this.stackMultiplier = stackMultiplier;
            this.limitedStacks = limitedStacks;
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

    /** Botania has its own chest, barrel, tank, backpack and upgrades for this metal. */
    public boolean isBotanias() {
        return this == ELEMENTIUM || this == TERRASTEEL || this == GAIA;
    }

    boolean hasStackUpgrade() {
        return step.stackMultiplier > 0;
    }

    /** The storage this metal's upgrade item works on. */
    StorageFamily before() {
        return switch (this) {
            case NOCTITE, WITHERITE, ELEMENTIUM -> StorageFamily.NETHERITE;
            default -> StorageFamily.of(values()[ordinal() - 1]);
        };
    }

    static String title(String id) {
        StringBuilder title = new StringBuilder();
        for (String word : id.split("_")) {
            title.append(title.isEmpty() ? "" : " ")
                    .append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1));
        }
        return title.toString();
    }
}
