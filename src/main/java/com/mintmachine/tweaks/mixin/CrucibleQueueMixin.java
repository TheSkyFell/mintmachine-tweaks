package com.mintmachine.tweaks.mixin;

import dev.lopyluna.slag.content.blocks.multiblock.FluidMultiBlockEntity;
import dev.lopyluna.slag.content.blocks.multiblock.MultiQueue;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Slag n' Embers keeps one work list per dimension for joining and lighting its Crucibles, and goes through it on the
 * server thread. Tessellate ticks machines on other threads, so a Crucible or a pump filling one could add to the list
 * at that very moment, which crashed the server (ConcurrentModificationException in MultiQueue.drain). Work that comes
 * from another thread is now handed to the server thread.
 */
@Pseudo
@Mixin(targets = "dev.lopyluna.slag.content.blocks.multiblock.MultiQueue", remap = false)
abstract class CrucibleQueueMixin {
    @Inject(method = "settle(Ldev/lopyluna/slag/content/blocks/multiblock/FluidMultiBlockEntity;Ljava/util/List;Ljava/util/List;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void mintmachine_tweaks$settleOnServerThread(FluidMultiBlockEntity controller,
            List<MultiQueue.Sweep> urgent, List<MultiQueue.Sweep> later, CallbackInfo ci) {
        MinecraftServer server = mintmachine_tweaks$otherThread(controller.getLevel());
        if (server != null) {
            server.execute(() -> {
                if (!controller.isRemoved()) {
                    MultiQueue.settle(controller, urgent, later);
                }
            });
            ci.cancel();
        }
    }

    @Inject(method = "connect", at = @At("HEAD"), cancellable = true, require = 0)
    private static void mintmachine_tweaks$connectOnServerThread(Level level, MultiQueue.Area area, boolean inside,
            CallbackInfo ci) {
        MinecraftServer server = mintmachine_tweaks$otherThread(level);
        if (server != null) {
            server.execute(() -> MultiQueue.connect(level, area, inside));
            ci.cancel();
        }
    }

    /** The server, if this isn't its own thread; null if the call can go ahead. */
    @Unique
    private static MinecraftServer mintmachine_tweaks$otherThread(Level level) {
        MinecraftServer server = level == null ? null : level.getServer();
        return server == null || server.isSameThread() ? null : server;
    }
}
