package com.mintmachine.tweaks.quests;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * Brings a world's BRNQuest book up to date with the pack's when the world starts. BRNQuest copies the pack's book
 * ({@code config/brnquest/workspace}) into a world only when the world has none, so after a pack update existing
 * worlds keep the old book until someone runs {@code /brnquest author deploy --replace} and
 * {@code /brnquest author reload}. This runs those two commands at start, but only when the pack's book changed
 * since the world last took it: quest edits made in game stay until the pack's own book changes. BRNQuest keeps the
 * replaced copy in the world's {@code brnquest-backups} folder, and player progress is kept.
 */
public final class QuestBookUpdate {
    static final String PACK_DIRECTORY = "brnquest-workspace";
    /** The pack book fingerprint this world last took, in the world's {@code data} folder. */
    static final String MARKER = "mintmachine_tweaks_quest_book.txt";

    private QuestBookUpdate() {
    }

    /** Called from the mod constructor when BRNQuest is installed. */
    public static void register() {
        // After BRNQuest's own start listener, which copies the book into a world that has none
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, QuestBookUpdate::serverStarted);
    }

    private static void serverStarted(ServerStartedEvent event) {
        try {
            check(event.getServer());
        } catch (Exception e) {
            PackTweaks.LOG.error("[Pack Tweaks] Quest book check failed; the world's quest book was left as it was", e);
        }
    }

    private static void check(MinecraftServer server) throws IOException {
        Path pack = server.getServerDirectory().resolve("config/brnquest/workspace").toAbsolutePath().normalize();
        Path world = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        Path deployed = world.resolve("datapacks").resolve(PACK_DIRECTORY);
        Path marker = world.resolve("data").resolve(MARKER);

        String packHash = QuestBookSync.hashTree(pack);
        String worldHash = QuestBookSync.hashTree(deployed);
        String lastSynced = Files.isRegularFile(marker)
                ? Files.readString(marker, StandardCharsets.UTF_8).trim()
                : null;

        switch (QuestBookSync.decide(packHash, worldHash, lastSynced)) {
            case NO_PACK_BOOK, NOT_DEPLOYED -> {
            }
            case UP_TO_DATE -> {
                if (!packHash.equals(lastSynced)) {
                    writeMarker(marker, packHash);
                }
            }
            case KEEP_WORLD_EDITS -> PackTweaks.LOG.info("[Pack Tweaks] Quest book: the pack's book is the one this "
                    + "world last took, and the world's copy was edited in game since; keeping the world's copy");
            case REPLACE -> {
                PackTweaks.LOG.info("[Pack Tweaks] Quest book: the pack's book changed; updating this world's copy "
                        + "(BRNQuest keeps the old one in brnquest-backups)");
                if (run(server, "brnquest author deploy --replace")) {
                    writeMarker(marker, packHash);
                    run(server, "brnquest author reload");
                    PackTweaks.LOG.info("[Pack Tweaks] Quest book: updated");
                } else {
                    PackTweaks.LOG.warn("[Pack Tweaks] Quest book: BRNQuest couldn't copy the pack's book in; the "
                            + "world keeps its old one");
                }
            }
        }
    }

    /** Runs a command as the server and returns whether it reported success. */
    private static boolean run(MinecraftServer server, String command) {
        boolean[] ok = {false};
        CommandSourceStack source = server.createCommandSourceStack()
                .withCallback((success, result) -> ok[0] = success && result > 0);
        server.getCommands().performPrefixedCommand(source, command);
        return ok[0];
    }

    private static void writeMarker(Path marker, String hash) throws IOException {
        Files.createDirectories(marker.getParent());
        Files.writeString(marker, hash + "\n", StandardCharsets.UTF_8);
    }
}
