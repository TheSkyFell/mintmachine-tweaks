package com.mintmachine.tweaks.threads;

import com.google.common.collect.Multimap;
import com.google.common.collect.Multimaps;
import com.google.common.collect.Table;
import com.google.common.collect.Tables;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Makes plain collections safe for several threads. {@link SharedListsPlugin} puts a call to {@code share} in front of
 * the fields named in {@link SharedListsTable}, and picks the one that has the field's type.
 */
public final class SharedLists {
    private SharedLists() {}

    public static <K, V> Map<K, V> share(Map<K, V> map) {
        return map == null || map instanceof SharedMap ? map : new SharedMap<>(map, false);
    }

    /** Also shares the lists, sets and maps in the map. */
    public static <K, V> Map<K, V> shareDeep(Map<K, V> map) {
        return map == null || map instanceof SharedMap ? map : new SharedMap<>(map, true);
    }

    public static <E> List<E> share(List<E> list) {
        return list == null || list instanceof SharedCollection ? list : new SharedList<>(list);
    }

    public static <E> Set<E> share(Set<E> set) {
        return set == null || set instanceof SharedCollection ? set : new SharedSet<>(set);
    }

    public static <E> Deque<E> share(Deque<E> deque) {
        return deque == null || deque instanceof SharedArrayDeque ? deque : new SharedArrayDeque<>(deque);
    }

    public static <E> ArrayDeque<E> share(ArrayDeque<E> deque) {
        return deque == null || deque instanceof SharedArrayDeque ? deque : new SharedArrayDeque<>(deque);
    }

    public static <K, V> WeakHashMap<K, V> share(WeakHashMap<K, V> map) {
        return map == null || map instanceof SharedWeakHashMap ? map : new SharedWeakHashMap<>(map);
    }

    public static <K, V> Object2ObjectArrayMap<K, V> share(Object2ObjectArrayMap<K, V> map) {
        return map == null || map instanceof SharedArrayMap ? map : new SharedArrayMap<>(map);
    }

    public static <V> Long2ObjectOpenHashMap<V> share(Long2ObjectOpenHashMap<V> map) {
        return map == null || map instanceof SharedLongMap ? map : new SharedLongMap<>(map);
    }

    public static <R, C, V> Table<R, C, V> share(Table<R, C, V> table) {
        return table == null ? null : Tables.synchronizedTable(table);
    }

    public static <K, V> Multimap<K, V> share(Multimap<K, V> map) {
        return map == null ? null : Multimaps.synchronizedMultimap(map);
    }

    /** What a deep map stores in place of a value. */
    static Object shareValue(Object value) {
        if (value instanceof SharedArrayDeque || value instanceof SharedCollection || value instanceof SharedMap) {
            return value;
        }
        if (value instanceof Map<?, ?> map) {
            return new SharedMap<>(map, false);
        }
        if (value instanceof List<?> list) {
            return new SharedList<>(list);
        }
        if (value instanceof Set<?> set) {
            return new SharedSet<>(set);
        }
        return value instanceof ArrayDeque<?> deque ? new SharedArrayDeque<>(deque) : value;
    }
}
