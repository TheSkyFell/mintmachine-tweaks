package com.mintmachine.tweaks.threads;

import com.google.common.collect.MapMaker;

import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Predicate;

/**
 * Which animal is going to which feeding trough, safe to use from several threads. It extends {@link WeakHashMap} only
 * because Quark's field has that type; everything Quark does with it goes to the concurrent map inside.
 *
 * <p>The idea is Tessellate's (MIT, TexBoobcat), whose own patch only accepts the Quark versions it was written for.
 */
public final class TroughCache<K, V> extends WeakHashMap<K, V> {
    private final ConcurrentMap<K, V> map = new MapMaker().weakKeys().makeMap();

    @Override
    public V get(Object key) {
        return map.get(key);
    }

    @Override
    public V put(K key, V value) {
        return map.put(key, value);
    }

    @Override
    public V remove(Object key) {
        return map.remove(key);
    }

    @Override
    public boolean containsKey(Object key) {
        return map.containsKey(key);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        return map.entrySet();
    }

    /**
     * The entries one animal may check: its own, and those of animals that are gone. Another thread may be moving any
     * other animal right now. An entry of a gone animal is taken out here, so that only one thread gets to clear it up.
     */
    public Set<Map.Entry<K, V>> entriesFor(K own, Predicate<? super K> gone) {
        List<Map.Entry<K, V>> entries = new ArrayList<>(1);
        for (Map.Entry<K, V> entry : map.entrySet()) {
            K key = entry.getKey();
            boolean mine = gone.test(key) ? map.remove(key, entry.getValue()) : key == own;
            if (mine) {
                entries.add(entry);
            }
        }
        return new AbstractSet<>() {
            @Override
            public Iterator<Map.Entry<K, V>> iterator() {
                return new RemovingIterator(entries.iterator());
            }

            @Override
            public int size() {
                return entries.size();
            }
        };
    }

    /** Goes through a list of entries; {@link #remove()} takes the entry out of the map. */
    private final class RemovingIterator implements Iterator<Map.Entry<K, V>> {
        private final Iterator<Map.Entry<K, V>> entries;
        private Map.Entry<K, V> last;

        private RemovingIterator(Iterator<Map.Entry<K, V>> entries) {
            this.entries = entries;
        }

        @Override
        public boolean hasNext() {
            return entries.hasNext();
        }

        @Override
        public Map.Entry<K, V> next() {
            last = entries.next();
            return last;
        }

        @Override
        public void remove() {
            map.remove(last.getKey(), last.getValue());
        }
    }
}
