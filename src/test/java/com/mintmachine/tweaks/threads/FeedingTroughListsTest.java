package com.mintmachine.tweaks.threads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Uses the two lists the way Quark's feeding trough does, on one thread and on several. */
class FeedingTroughListsTest {
    private static final class Animal {
        private volatile boolean gone;
    }

    @Test
    void anAnimalSeesItsOwnEntryAndThoseOfGoneAnimals() {
        TroughCache<Animal, String> cache = new TroughCache<>();
        Animal own = new Animal();
        Animal other = new Animal();
        Animal gone = new Animal();
        gone.gone = true;
        cache.put(own, "own");
        cache.put(other, "other");
        cache.put(gone, "gone");

        Set<Map.Entry<Animal, String>> entries = cache.entriesFor(own, a -> a.gone);
        assertEquals(Set.of("own", "gone"), Set.copyOf(entries.stream().map(Map.Entry::getValue).toList()));
        assertEquals(2, cache.size(), "the gone animal's entry is taken out at once");

        for (Iterator<Map.Entry<Animal, String>> it = entries.iterator(); it.hasNext(); ) {
            it.next();
            it.remove();
        }
        assertNull(cache.get(own));
        assertEquals("other", cache.get(other));
    }

    @Test
    void aPlayerStaysSetAsideUntilATroughIsFound() {
        TroughPlayers<String> players = new TroughPlayers<>();
        assertTrue(players.stream().findAny().isEmpty());
        players.add("first");
        assertEquals("first", players.stream().findAny().orElseThrow(), "no trough found: asked for again");
        players.remove("first");
        assertTrue(players.stream().findAny().isEmpty(), "in use");
        players.add("second");
        players.remove("second");
        players.add("first");
        assertEquals("first", players.stream().findAny().orElseThrow(), "free again");
    }

    @Test
    void threadsNeverShareAPlayer() throws Exception {
        int threads = 8;
        int animalsEach = 20;
        TroughCache<Animal, Integer> cache = new TroughCache<>();
        TroughPlayers<Integer> players = new TroughPlayers<>();
        Set<Integer> inUse = ConcurrentHashMap.newKeySet();
        AtomicInteger made = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<?>> work = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            int seed = t;
            work.add(pool.submit(() -> {
                java.util.Random random = new java.util.Random(seed);
                Animal[] animals = new Animal[animalsEach];
                for (int i = 0; i < 40_000; i++) {
                    int n = random.nextInt(animalsEach);
                    if (animals[n] == null || animals[n].gone) {
                        animals[n] = new Animal();
                    }
                    step(cache, players, inUse, made, animals[n], random);
                    if (random.nextInt(10) == 0) {
                        animals[n].gone = true;
                    }
                }
            }));
        }
        pool.shutdown();
        for (Future<?> one : work) {
            one.get(60, TimeUnit.SECONDS);
        }
        int setAside = made.get() - inUse.size() - players.size();
        assertTrue(setAside >= 0 && setAside <= threads, "at most one set aside by each thread: " + setAside);
        assertTrue(made.get() <= threads * (animalsEach + 1) * 4, "players are used again: " + made.get());
    }

    /** One turn of Quark's FeedingTroughModule.modifyTempt. */
    private static void step(TroughCache<Animal, Integer> cache, TroughPlayers<Integer> players, Set<Integer> inUse,
            AtomicInteger made, Animal animal, java.util.Random random) {
        for (Iterator<Map.Entry<Animal, Integer>> it = cache.entriesFor(animal, a -> a.gone).iterator(); it.hasNext(); ) {
            Map.Entry<Animal, Integer> entry = it.next();
            if (entry.getKey().gone || random.nextInt(4) == 0) {
                it.remove();
                assertTrue(inUse.remove(entry.getValue()), "given back twice");
                players.add(entry.getValue());
            }
        }
        if (cache.get(animal) != null) {
            return;
        }
        Integer player = players.stream().findAny().orElse(null);
        if (player == null) {
            player = made.incrementAndGet();
            players.add(player);
        }
        if (random.nextBoolean()) {
            cache.put(animal, player);
            assertTrue(inUse.add(player), "two animals have one player");
            players.remove(player);
        }
    }
}
