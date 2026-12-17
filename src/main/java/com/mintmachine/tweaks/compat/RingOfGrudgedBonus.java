package com.mintmachine.tweaks.compat;

import com.mintmachine.tweaks.PackTweaks;

import io.wispforest.accessories.api.attributes.AccessoryAttributeBuilder;
import io.wispforest.accessories.api.events.AdjustAttributeModifierCallback;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

/**
 * L_Ender's Cataclysm's own "rings" and "waist" Curios slots are folded into the shared "ring" and "belt" slots by data
 * files (kubejs/data/accessories/tags/item/, kubejs/data/curios/tags/item/ and the rings/waist slot files). The Ring of
 * Grudged's +10 Additional Critical Damage is given by Cataclysm only in a slot named "rings", so this adds the same
 * bonus when it's worn in "ring". Accessories asks {@link AdjustAttributeModifierCallback} whenever it works out a worn
 * accessory's modifiers (and for the tooltip), Curios items included when the Accessories Compatibility Layer wraps
 * them. Only loaded when Accessories is installed. Up to 1.4.1 this listened to Curios' CurioAttributeModifierEvent.
 */
public final class RingOfGrudgedBonus {
    private RingOfGrudgedBonus() {}

    private static final ResourceLocation RING = ResourceLocation.parse("cataclysm:ring_of_grudged");
    private static final String SLOT = "ring";
    private static final ResourceLocation ATTRIBUTE = ResourceLocation.parse("cataclysm:additional_critical_damage");
    /** Cataclysm's own value (ModItems: withAttributes("rings", ADDITIONAL_CRITICAL_DAMAGE, 10, ADD_VALUE)). */
    private static final double BONUS = 10;

    /** Looked up on first use, once the registries are filled; empty if Cataclysm's attribute isn't there. */
    private static final class Bonus {
        static final Holder<Attribute> ATTRIBUTE = find();

        private static Holder<Attribute> find() {
            Holder<Attribute> found = BuiltInRegistries.ATTRIBUTE.getHolder(RingOfGrudgedBonus.ATTRIBUTE)
                    .map(h -> (Holder<Attribute>) h)
                    .orElse(null);
            if (found == null) {
                PackTweaks.LOG.error("[Pack Tweaks] {} is not registered; the Ring of Grudged gets no bonus in the "
                        + "ring slot", RingOfGrudgedBonus.ATTRIBUTE);
            }
            return found;
        }
    }

    public static void register() {
        AdjustAttributeModifierCallback.EVENT.register(RingOfGrudgedBonus::onModifiers);
    }

    private static void onModifiers(ItemStack stack, SlotReference reference, AccessoryAttributeBuilder builder) {
        if (!SLOT.equals(reference.slotName())) {
            return;
        }
        if (stack.isEmpty() || !RING.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
            return;
        }
        Holder<Attribute> attribute = Bonus.ATTRIBUTE;
        if (attribute == null) {
            return;
        }
        // One id per ring slot, so two rings in two slots both count (as they did in Cataclysm's two slots)
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("mintmachine", "ring_of_grudged_" + SLOT + "_"
                + reference.slot());
        builder.addStackable(attribute, id, BONUS, AttributeModifier.Operation.ADD_VALUE);
    }
}
