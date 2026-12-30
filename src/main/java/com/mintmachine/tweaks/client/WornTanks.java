package com.mintmachine.tweaks.client;

import com.jopgood.cfwinfo.common.data.TankDataManager;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * What Create: Fuel and Water Information's overlay shows besides the chest slot and the main hand, the only two places
 * it looks at itself: jetpacks and fuel and water tanks in accessory slots (Curios, or Accessories with its Curios
 * layer). Client only; used by the two overlay mixins.
 */
public final class WornTanks {
    private static final boolean CURIOS = ModList.get() != null && ModList.get().isLoaded("curios");
    private static final ResourceLocation BACK_JETPACK =
            ResourceLocation.fromNamespaceAndPath("create_sa", "curios_jetpack");
    /**
     * What Create Stuff and Netherite Additions' jetpack and exoskeleton hold; the overlay takes 1600 for all items.
     */
    private static final double NETHERITE_CAPACITY = 6400;

    private static Player seenPlayer;
    private static int seenTick = -1;
    private static List<ItemStack> seen = List.of();

    private WornTanks() {
    }

    /** The tanks and jetpacks in the player's accessory slots, in slot order. Looked up once a tick. */
    public static List<ItemStack> inSlots(Player player) {
        if (!CURIOS || player == null) {
            return List.of();
        }
        if (player != seenPlayer || player.tickCount != seenTick) {
            seenPlayer = player;
            seenTick = player.tickCount;
            seen = Slots.find(player);
        }
        return seen;
    }

    /** Every item the overlay draws: the chest slot and the main hand as before, then the accessory slots. */
    public static List<ItemStack> all(Player player) {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack stack : new ItemStack[] {player.getItemBySlot(EquipmentSlot.CHEST), player.getMainHandItem()}) {
            if (holdsFuelOrWater(stack)) {
                out.add(stack);
            }
        }
        out.addAll(inSlots(player));
        return out;
    }

    private static boolean holdsFuelOrWater(ItemStack stack) {
        return TankDataManager.canItemStoreFuel(stack) || TankDataManager.canItemStoreWater(stack);
    }

    /** Create Stuff 'N Additions' Back Jetpack runs on fuel and water; the overlay's own list doesn't have it. */
    public static boolean isBackJetpack(ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(BACK_JETPACK);
    }

    /** How full an item is from its level: the overlay's own answer, or a corrected one for the netherite gear. */
    public static double fraction(ItemStack stack, double level, double overlaysAnswer) {
        if (stack.isEmpty() || !BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("create_nj")) {
            return overlaysAnswer;
        }
        return Math.max(0, Math.min(1, level / NETHERITE_CAPACITY));
    }

    /** Only loaded with Curios. */
    private static final class Slots {
        private static List<ItemStack> find(Player player) {
            List<ItemStack> out = new ArrayList<>();
            CuriosApi.getCuriosInventory(player).ifPresent(inv -> {
                for (ICurioStacksHandler handler : inv.getCurios().values()) {
                    IDynamicStackHandler stacks = handler.getStacks();
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        ItemStack stack = stacks.getStackInSlot(i);
                        if (!stack.isEmpty() && holdsFuelOrWater(stack)) {
                            out.add(stack);
                        }
                    }
                }
            });
            return out;
        }
    }
}
