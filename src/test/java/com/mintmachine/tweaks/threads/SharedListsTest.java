package com.mintmachine.tweaks.threads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

class SharedListsTest {
    @Test
    void theMixinsNameTheClassesOfTheTable() throws IOException {
        String folder = "src/main/java/com/mintmachine/tweaks/threads/mixin/";
        String source = Files.readString(Path.of(folder + "SharedListsMixin.java"))
                + Files.readString(Path.of(folder + "SharedListsInterfaceMixin.java"));
        Set<String> targets = Pattern.compile("\"([\\w.$]+)\"").matcher(source).results()
                .map(found -> found.group(1)).collect(Collectors.toCollection(TreeSet::new));
        assertEquals(new TreeSet<>(SharedListsTable.fields().keySet()), targets);
    }

    @Test
    void aMapBehavesAsTheOneInside() {
        Map<String, Integer> map = SharedLists.share(new HashMap<>(Map.of("a", 1, "b", 2)));
        assertSame(map, SharedLists.share(map));
        assertEquals(1, map.get("a"));
        assertNull(map.put("c", 3));
        assertEquals(3, map.computeIfAbsent("c", key -> 9));
        assertEquals(4, map.computeIfAbsent("d", key -> 4));
        assertNull(map.computeIfAbsent("e", key -> null));
        assertEquals(5, map.merge("d", 1, Integer::sum));
        assertTrue(map.entrySet().removeIf(entry -> entry.getValue() > 2));
        assertEquals(Map.of("a", 1, "b", 2), map);
        assertTrue(map.keySet().remove("a"));
        assertTrue(map.values().remove(2));
        assertTrue(map.isEmpty());
        map.put("x", 1);
        map.entrySet().iterator().next().setValue(7);
        assertEquals(7, map.get("x"));
        map.keySet().retainAll(Set.of());
        assertEquals(0, map.size());
    }

    @Test
    void aDeepMapKeepsWritingToTheListItWasGiven() {
        Map<String, List<Integer>> map = SharedLists.shareDeep(new HashMap<>());
        List<Integer> mine = new ArrayList<>();
        map.put("a", mine);
        mine.add(1);
        map.get("a").add(2);
        assertEquals(List.of(1, 2), mine);
        assertInstanceOf(SharedList.class, map.get("a"));
        assertInstanceOf(SharedList.class, map.computeIfAbsent("b", key -> new ArrayList<>()));
        assertSame(map.get("b"), map.computeIfAbsent("b", key -> new ArrayList<>()));
        List<Integer> before = map.get("a");
        map.put("a", before);
        assertSame(before, map.get("a"));
    }

    @Test
    void listsSetsAndQueues() {
        List<Integer> list = SharedLists.share(new ArrayList<>(List.of(3, 1, 2)));
        list.sort(null);
        for (Integer i : list) {
            list.add(i + 10);
        }
        assertEquals(List.of(1, 2, 3, 11, 12, 13), list);
        assertTrue(list.removeIf(i -> i > 10));
        assertEquals(1, list.remove(0));
        assertEquals(new HashSet<>(List.of(1)), SharedLists.share(new HashSet<>(List.of(1))));

        ArrayDeque<Integer> deque = SharedLists.share(new ArrayDeque<>(List.of(1, 2, 3)));
        deque.add(4);
        deque.push(0);
        assertEquals(0, deque.poll());
        assertEquals(1, deque.pop());
        assertEquals(4, deque.pollLast());
        deque.removeIf(i -> i == 2);
        assertEquals(List.of(3), new ArrayList<>(deque));
        assertEquals(3, deque.remove());
        assertNull(deque.poll());
        assertTrue(deque.isEmpty());

        WeakHashMap<String, Integer> weak = SharedLists.share(new WeakHashMap<>());
        weak.computeIfAbsent("a", key -> 1);
        assertEquals(1, weak.remove("a"));
        assertTrue(weak.isEmpty());
    }

    @Test
    void aDrainedListKeepsWhatCameMeanwhile() {
        DrainedList<Integer> list = new DrainedList<>();
        list.add(1);
        for (Integer i : list) {
            list.add(i + 1);
        }
        list.clear();
        assertEquals(1, list.size());
        assertEquals(2, list.iterator().next());
        assertTrue(list.isEmpty());
    }

    @Test
    void severalThreadsAtOnce() throws Exception {
        Map<Integer, List<Integer>> map = SharedLists.shareDeep(new HashMap<>());
        ArrayDeque<Integer> deque = SharedLists.share(new ArrayDeque<>());
        Map<Object, Integer> weak = SharedLists.share(new WeakHashMap<>());
        int threads = 8;
        int rounds = 20_000;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<Integer>> work = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            work.add(pool.submit(() -> {
                int taken = 0;
                for (int i = 0; i < rounds; i++) {
                    map.computeIfAbsent(i % 50, key -> new ArrayList<>()).add(i);
                    deque.add(i);
                    if (i % 2 == 0 && deque.poll() != null) {
                        taken++;
                    }
                    weak.put(new Object(), i);
                    if (i % 500 == 0) {
                        map.values().forEach(list -> list.forEach(one -> { }));
                        deque.forEach(one -> { });
                        weak.entrySet().removeIf(entry -> entry.getValue() % 3 == 0);
                    }
                }
                return taken;
            }));
        }
        pool.shutdown();
        int taken = 0;
        for (Future<Integer> one : work) {
            taken += one.get(60, TimeUnit.SECONDS);
        }
        assertEquals(threads * rounds, map.values().stream().mapToInt(List::size).sum(), "nothing lost");
        assertEquals(threads * rounds, deque.size() + taken, "nothing lost or doubled");
        assertFalse(map.containsKey(50));
    }
}
