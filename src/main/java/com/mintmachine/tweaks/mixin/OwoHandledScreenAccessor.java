package com.mintmachine.tweaks.mixin;

import io.wispforest.owo.ui.core.OwoUIAdapter;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Client only: whether an owo screen has been built yet. */
@Pseudo
@Mixin(targets = "io.wispforest.owo.ui.base.BaseOwoHandledScreen", remap = false)
public interface OwoHandledScreenAccessor {
    @Accessor(value = "uiAdapter", remap = false)
    OwoUIAdapter<?> mintmachine_tweaks$uiAdapter();
}
