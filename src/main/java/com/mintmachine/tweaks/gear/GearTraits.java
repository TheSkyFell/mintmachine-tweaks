package com.mintmachine.tweaks.gear;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.silentchaos512.gear.api.util.DataResource;
import net.silentchaos512.gear.gear.trait.Trait;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.gear.util.TraitHelper;

/**
 * Asks Silent Gear whether a tool or a piece of armor has one of the pack's perks. The perks are Silent Gear traits in
 * the pack's data ({@code data/mintmachine/silentgear_traits}); the ones here have no effect in that file, and
 * {@link GearPowers} does the work. Always false without Silent Gear.
 */
public final class GearTraits {
    /** Mana the wearer carries pays for wear, and mends it: Manasteel, Elementium, Terrasteel, Gaia. */
    public static final String MANA_FED = "mana_fed";
    public static final String TORCH_BEARER = "torch_bearer";
    public static final String SAPLING_BEARER = "sapling_bearer";
    public static final String MANA_AFFINITY = "mana_affinity";
    public static final String FAIRY_BLESSING = "fairy_blessing";
    public static final String ELVEN_SIFTING = "elven_sifting";
    public static final String SANDFALL = "sandfall";
    public static final String BEHEADING = "beheading";
    public static final String WATERING = "watering";
    public static final String TERRA_BEAM = "terra_beam";
    public static final String GAIA_BEAM = "gaia_beam";
    public static final String TERRA_FELLING = "terra_felling";
    public static final String GAIA_FELLING = "gaia_felling";
    public static final String WILL_OF_THE_ANCIENTS = "will_of_the_ancients";
    public static final String GAZE_OF_HEAT = "gaze_of_heat";
    public static final String FLAME_REFLEX = "flame_reflex";
    public static final String LAVA_WALKER = "lava_walker";
    public static final String GHOST_VISION = "ghost_vision";
    public static final String UNDEAD_REVIVE = "undead_revive";
    public static final String GHOST_DODGE = "ghost_dodge";
    public static final String GHOST_STEP = "ghost_step";
    /** Awakened supremium, all four pieces: flight. */
    public static final String SKYBORNE = "skyborne";
    public static final String KNIGHTLY = "knightly";
    public static final String UNDERGARDEN_MIGHT = "undergarden_might";

    static final EquipmentSlot[] ARMOR = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private static final boolean LOADED = ModList.get().isLoaded("silentgear");

    private GearTraits() {
    }

    public static boolean has(ItemStack stack, String trait) {
        return LOADED && !stack.isEmpty() && Lookup.has(stack, trait);
    }

    public static boolean wears(LivingEntity entity, EquipmentSlot slot, String trait) {
        return LOADED && has(entity.getItemBySlot(slot), trait);
    }

    /** All four pieces have the perk. */
    public static boolean wearsSet(LivingEntity entity, String trait) {
        for (EquipmentSlot slot : ARMOR) {
            if (!wears(entity, slot, trait)) {
                return false;
            }
        }
        return true;
    }

    /** Silent Gear's classes stay in here, so nothing asks for them when the mod isn't there. */
    private static final class Lookup {
        private static final Map<String, DataResource<Trait>> TRAITS = new ConcurrentHashMap<>();

        static boolean has(ItemStack stack, String trait) {
            return GearHelper.isGear(stack)
                    && !GearHelper.isBroken(stack)
                    && TraitHelper.getTraitLevel(
                                    stack,
                                    TRAITS.computeIfAbsent(
                                            trait,
                                            t -> DataResource.trait(
                                                    ResourceLocation.fromNamespaceAndPath("mintmachine", t))))
                            > 0;
        }
    }
}
