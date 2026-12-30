package velrondevs.botania.api.mana;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Stub of Botania Revived 3.0.10's ManaItemHandler (only what the mods use). */
public interface ManaItemHandler {
    static ManaItemHandler instance() {
        throw new UnsupportedOperationException("stub");
    }

    default boolean dispatchManaExact(ItemStack stack, Player player, int manaToSend, boolean add) {
        throw new UnsupportedOperationException("stub");
    }

    default boolean requestManaExactForTool(ItemStack stack, Player player, int manaToGet, boolean remove) {
        throw new UnsupportedOperationException("stub");
    }
}
