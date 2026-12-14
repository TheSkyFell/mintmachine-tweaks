package com.mintmachine.tweaks.quests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.mintmachine.tweaks.quests.QuestBookSync.Action;

class QuestBookSyncTest {
    @TempDir
    Path tmp;

    @Test
    void decidesFromThePackTheWorldAndTheLastSync() {
        assertEquals(Action.NO_PACK_BOOK, QuestBookSync.decide(null, "w", null));
        assertEquals(Action.NOT_DEPLOYED, QuestBookSync.decide("p", null, null));
        assertEquals(Action.UP_TO_DATE, QuestBookSync.decide("p", "p", null));
        assertEquals(Action.UP_TO_DATE, QuestBookSync.decide("p", "p", "old"));
        // never recorded: an existing world from before this feature takes the pack's book
        assertEquals(Action.REPLACE, QuestBookSync.decide("p", "w", null));
        // the pack's book changed since the last sync
        assertEquals(Action.REPLACE, QuestBookSync.decide("p2", "p1", "p1"));
        assertEquals(Action.REPLACE, QuestBookSync.decide("p2", "edited", "p1"));
        // same pack book as last time, world copy edited in game
        assertEquals(Action.KEEP_WORLD_EDITS, QuestBookSync.decide("p", "edited", "p"));
    }

    @Test
    void missingOrEmptyFolderHasNoHash() throws IOException {
        assertNull(QuestBookSync.hashTree(tmp.resolve("missing")));
        Path empty = Files.createDirectories(tmp.resolve("empty/data"));
        assertNull(QuestBookSync.hashTree(empty.getParent()));
    }

    @Test
    void sameFilesHashTheSameWherever() throws IOException {
        Path a = book(tmp.resolve("a"), "{\"title\":\"Main\"}");
        Path b = book(tmp.resolve("b"), "{\"title\":\"Main\"}");
        assertNotNull(QuestBookSync.hashTree(a));
        assertEquals(QuestBookSync.hashTree(a), QuestBookSync.hashTree(b));
    }

    @Test
    void contentOrNameChangesTheHash() throws IOException {
        Path a = book(tmp.resolve("a"), "{\"title\":\"Main\"}");
        Path b = book(tmp.resolve("b"), "{\"title\":\"Main!\"}");
        assertNotEquals(QuestBookSync.hashTree(a), QuestBookSync.hashTree(b));

        Path c = book(tmp.resolve("c"), "{\"title\":\"Main\"}");
        Files.move(c.resolve("data/mintmachine/brnquest/books/main.json"),
                c.resolve("data/mintmachine/brnquest/books/other.json"));
        assertNotEquals(QuestBookSync.hashTree(a), QuestBookSync.hashTree(c));

        Path d = book(tmp.resolve("d"), "{\"title\":\"Main\"}");
        Files.writeString(d.resolve("data/mintmachine/brnquest/chapters/new.json"), "{}");
        assertNotEquals(QuestBookSync.hashTree(a), QuestBookSync.hashTree(d));
    }

    private static Path book(Path root, String book) throws IOException {
        Files.createDirectories(root.resolve("data/mintmachine/brnquest/books"));
        Files.createDirectories(root.resolve("data/mintmachine/brnquest/chapters"));
        Files.writeString(root.resolve("pack.mcmeta"), "{\"pack\":{\"pack_format\":48,\"description\":\"x\"}}");
        Files.writeString(root.resolve("data/mintmachine/brnquest/books/main.json"), book);
        return root;
    }
}
