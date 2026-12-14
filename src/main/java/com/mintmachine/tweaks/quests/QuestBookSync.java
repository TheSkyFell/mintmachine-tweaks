package com.mintmachine.tweaks.quests;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

/**
 * Plain logic for {@link QuestBookUpdate}: fingerprints a quest book folder and decides whether a world's copy of
 * the pack's BRNQuest book should be replaced.
 */
public final class QuestBookSync {
    /** What to do with a world's quest book at start. */
    public enum Action {
        /** The pack has no quest book folder (or it is empty). */
        NO_PACK_BOOK,
        /** The world has no copy yet; BRNQuest copies the pack's book in itself. */
        NOT_DEPLOYED,
        /** The world's copy is the pack's book. */
        UP_TO_DATE,
        /** The pack's book is the one this world last took, and the world's copy was edited in game since: keep it. */
        KEEP_WORLD_EDITS,
        /** The pack's book changed since this world last took it (or the world never recorded one): replace. */
        REPLACE
    }

    private QuestBookSync() {
    }

    /**
     * @param packHash   fingerprint of {@code config/brnquest/workspace}, or null when missing or empty
     * @param worldHash  fingerprint of the world's {@code datapacks/brnquest-workspace}, or null when missing
     * @param lastSynced the pack fingerprint this world last took, or null when none was recorded
     */
    public static Action decide(String packHash, String worldHash, String lastSynced) {
        if (packHash == null) {
            return Action.NO_PACK_BOOK;
        }
        if (worldHash == null) {
            return Action.NOT_DEPLOYED;
        }
        if (packHash.equals(worldHash)) {
            return Action.UP_TO_DATE;
        }
        if (packHash.equals(lastSynced)) {
            return Action.KEEP_WORLD_EDITS;
        }
        return Action.REPLACE;
    }

    /**
     * SHA-256 over every regular file under {@code root}: its path relative to {@code root} (with {@code /}) and its
     * bytes, in path order. Null when the folder is missing or holds no files.
     */
    public static String hashTree(Path root) throws IOException {
        if (!Files.isDirectory(root)) {
            return null;
        }
        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(Files::isRegularFile)
                    .sorted(Comparator.comparing(path -> relative(root, path)))
                    .toList();
        }
        if (files.isEmpty()) {
            return null;
        }
        MessageDigest digest = sha256();
        for (Path file : files) {
            byte[] name = relative(root, file).getBytes(StandardCharsets.UTF_8);
            byte[] data = Files.readAllBytes(file);
            digest.update(ByteBuffer.allocate(4).putInt(name.length).array());
            digest.update(name);
            digest.update(ByteBuffer.allocate(8).putLong(data.length).array());
            digest.update(data);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private static String relative(Path root, Path file) {
        return root.relativize(file).toString().replace('\\', '/');
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
