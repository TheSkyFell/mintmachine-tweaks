package com.mintmachine.tweaks.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Lets {@code BossArenas} change its countdown's text. */
@Mixin(Display.TextDisplay.class)
public interface TextDisplayInvoker {
    @Invoker("setText")
    void mintmachine_tweaks$setText(Component text);
}
