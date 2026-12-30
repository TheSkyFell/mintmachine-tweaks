package com.mintmachine.tweaks.storage.mixin;

import com.mintmachine.tweaks.storage.StorageSettings;
import com.mintmachine.tweaks.storage.StorageMetal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import net.p3pp3rf1y.sophisticatedstorage.Config;
import net.p3pp3rf1y.sophisticatedstorage.block.TankTier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tanks take their size from an enum; this adds one constant for each of our metals, behind those of Sophisticated and
 * any other mod.
 */
@Mixin(value = TankTier.class, remap = false)
abstract class TankTierMixin {
    @Shadow
    @Final
    @Mutable
    private static TankTier[] $VALUES;

    @Invoker("<init>")
    private static TankTier mintmachine$create(String name, int ordinal, Supplier<Config.Server.TankConfig> config) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"), require = 1)
    private static void mintmachine$addMetals(CallbackInfo ci) {
        List<TankTier> tiers = new ArrayList<>(Arrays.asList($VALUES));
        for (StorageMetal metal : StorageMetal.values()) {
            if (metal.isBotanias()) {
                continue; // Botania adds its own
            }
            tiers.add(mintmachine$create(metal.name(), tiers.size(), StorageSettings.tank(metal)));
        }
        $VALUES = tiers.toArray(TankTier[]::new);
    }
}
