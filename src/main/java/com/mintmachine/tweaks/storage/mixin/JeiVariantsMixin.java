package com.mintmachine.tweaks.storage.mixin;

import com.mintmachine.tweaks.storage.StorageContent;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.p3pp3rf1y.sophisticatedstorage.compat.recipeviewers.common.subtypes.BarrelSubtypeInterpreter;
import net.p3pp3rf1y.sophisticatedstorage.compat.recipeviewers.common.subtypes.ChestSubtypeInterpreter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tells JEI that our chests and barrels differ by wood and colour, by the same rules as the netherite ones. */
@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedstorage.compat.recipeviewers.jei.StorageJeiPlugin", remap = false)
abstract class JeiVariantsMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "createCatalog", at = @At("HEAD"))
    private static void mintmachine$addVariants(Map interpreters, CallbackInfoReturnable<?> cir) {
        Object chest = new ChestSubtypeInterpreter();
        Object barrel = new BarrelSubtypeInterpreter();
        for (StorageContent.Storage storage : StorageContent.all()) {
            interpreters.put((BlockItem) storage.chestItem().get(), chest);
            interpreters.put((BlockItem) storage.barrelItem().get(), barrel);
        }
        for (Item item : StorageContent.limitedBarrelItems()) {
            interpreters.put((BlockItem) item, barrel);
        }
    }
}
