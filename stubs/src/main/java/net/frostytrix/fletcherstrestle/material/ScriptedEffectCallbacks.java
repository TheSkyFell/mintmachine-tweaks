package net.frostytrix.fletcherstrestle.material;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Fletcher's Trestle 1.21.1-2.10.1 */
public final class ScriptedEffectCallbacks {
    private ScriptedEffectCallbacks() {
    }

    public interface Handler {
        default void onProjectileFired(LivingEntity shooter, ItemStack weapon, Entity projectile) {
        }
    }

    public static void register(ResourceLocation id, Handler handler) {
        throw new UnsupportedOperationException();
    }
}
