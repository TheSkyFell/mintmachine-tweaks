package com.mintmachine.tweaks.threads.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** {@link SharedListsMixin} for interfaces. */
@Pseudo
@Mixin(targets = "com.aetherteam.aether.block.FreezingBlock", remap = false)
interface SharedListsInterfaceMixin {}
