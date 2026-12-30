package com.mintmachine.tweaks.bosses;

import java.util.List;

import com.mintmachine.tweaks.bosses.ArenaBook.Arena;
import com.mintmachine.tweaks.bosses.ArenaBook.State;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * For operators: {@code /bosstimer list} (clocks that run), {@code /bosstimer ready} (the nearest arena with a running
 * clock: time's up) and {@code /bosstimer set <hours>} (the nearest running clock).
 */
final class ArenaCommand {
    private ArenaCommand() {
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("bosstimer")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("list").executes(c -> list(c.getSource())))
                .then(Commands.literal("ready").executes(c -> set(c.getSource(), 0L)))
                .then(Commands.literal("set")
                        .then(Commands.argument("hours", DoubleArgumentType.doubleArg(0.0, 10000.0))
                                .executes(c -> set(
                                        c.getSource(),
                                        Math.round(DoubleArgumentType.getDouble(c, "hours") * 72000.0))))));
    }

    private static int list(CommandSourceStack source) {
        long now = BossArenas.now(source.getLevel());
        List<Arena> waiting = BossArenas.all(source.getServer()).stream()
                .filter(a -> a.state == State.WAITING)
                .toList();
        if (waiting.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("message.mintmachine_tweaks.boss_arena.none"), false);
        }
        for (Arena a : waiting) {
            source.sendSuccess(() -> Component.translatable("message.mintmachine_tweaks.boss_arena.entry",
                    BossArenas.name(a.boss), ArenaRules.clock(a.due - now), a.dimension.toString(), a.home.getX(),
                    a.home.getY(), a.home.getZ()), false);
        }
        return waiting.size();
    }

    private static int set(CommandSourceStack source, long ticks) {
        BlockPos pos = BlockPos.containing(source.getPosition());
        Arena best = null;
        for (Arena a : BossArenas.all(source.getServer())) {
            if (a.state == State.WAITING
                    && a.dimension.equals(source.getLevel().dimension().location())
                    && a.home.distSqr(pos) <= 256.0 * 256.0
                    && (best == null || a.home.distSqr(pos) < best.home.distSqr(pos))) {
                best = a;
            }
        }
        if (best == null) {
            source.sendFailure(Component.translatable("message.mintmachine_tweaks.boss_arena.no_clock"));
            return 0;
        }
        Arena arena = best;
        BossArenas.setClock(source.getLevel(), arena, ticks);
        source.sendSuccess(() -> Component.translatable("message.mintmachine_tweaks.boss_arena.set",
                BossArenas.name(arena.boss), ArenaRules.clock(ticks)), true);
        return 1;
    }
}
