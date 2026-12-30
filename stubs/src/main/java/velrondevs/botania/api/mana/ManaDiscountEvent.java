package velrondevs.botania.api.mana;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;

/** Stub of Botania Revived 3.0.10's ManaDiscountEvent (only what the mods use). */
public class ManaDiscountEvent extends Event {
    public Player getEntityPlayer() {
        throw new UnsupportedOperationException("stub");
    }

    public float getDiscount() {
        throw new UnsupportedOperationException("stub");
    }

    public void setDiscount(float discount) {
        throw new UnsupportedOperationException("stub");
    }
}
