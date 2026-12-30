package com.mintmachine.tweaks.mixin;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.mintmachine.tweaks.compat.TaczGunPackFolders;

import net.neoforged.fml.loading.FMLPaths;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * After TaCZ scans its {@code tacz} folder for gun packs, adds the gun packs found in {@code shaderpacks} and
 * {@code resourcepacks} ({@link TaczGunPackFolders}). TaCZ uses the same list for the client's assets and the server's
 * data. Without TaCZ the target doesn't exist and nothing applies.
 */
@Pseudo
@Mixin(targets = "com.tacz.guns.resource.GunPackLoader", remap = false)
abstract class TaczGunPackLoaderMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "scanExtensions(Ljava/nio/file/Path;)Ljava/util/List;", at = @At("RETURN"), cancellable = true,
            require = 0)
    private static void mintmachine_tweaks$moreFolders(Path scanned, CallbackInfoReturnable<List> cir) {
        List<?> found = cir.getReturnValue();
        List<Object> more =
                TaczGunPackFolders.extraPacks(scanned, FMLPaths.GAMEDIR.get(), found == null ? List.of() : found);
        if (!more.isEmpty()) {
            List<Object> all = found == null ? new ArrayList<>() : new ArrayList<>(found);
            all.addAll(more);
            cir.setReturnValue(all);
        }
    }
}
