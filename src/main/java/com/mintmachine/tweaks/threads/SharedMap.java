package com.mintmachine.tweaks.threads;

import java.util.AbstractCollection;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Lets several threads use one plain map, see {@link SharedCollection}. A deep one does the same for the plain lists,
 * sets and maps it holds, such as the list it keeps for each dimension.
 */
class SharedMap<K, V> implements Map<K, V> {
    private final Map<K, V> inner;
    private final boolean deep;
    private final Object lock = this;

    SharedMap(Map<K, V> inner, boolean deep) {
        this.inner = inner;
        this.deep = deep;
        if (deep) {
            inner.replaceAll((key, value) -> shared(value));
        }
    }

    @SuppressWarnings("unchecked")
    private V shared(V value) {
        return deep ? (V) SharedLists.shareValue(value) : value;
    }

    private List<Entry<K, V>> copy() {
        synchronized (lock) {
            List<Entry<K, V>> copy = new ArrayList<>(inner.size());
            for (Entry<K, V> entry : inner.entrySet()) {
                copy.add(new CopiedEntry(entry.getKey(), entry.getValue()));
            }
            return copy;
        }
    }

    private final class CopiedEntry extends AbstractMap.SimpleEntry<K, V> {
        private CopiedEntry(K key, V value) {
            super(key, value);
        }

        @Override
        public V setValue(V value) {
            put(getKey(), value);
            return super.setValue(value);
        }
    }

    @Override
    public int size() {
        synchronized (lock) {
            return inner.size();
        }
    }

    @Override
    public boolean isEmpty() {
        synchronized (lock) {
            return inner.isEmpty();
        }
    }

    @Override
    public boolean containsKey(Object key) {
        synchronized (lock) {
            return inner.containsKey(key);
        }
    }

    @Override
    public boolean containsValue(Object value) {
        synchronized (lock) {
            return inner.containsValue(value);
        }
    }

    @Override
    public V get(Object key) {
        synchronized (lock) {
            return inner.get(key);
        }
    }

    @Override
    public V getOrDefault(Object key, V other) {
        synchronized (lock) {
            return inner.getOrDefault(key, other);
        }
    }

    @Override
    public V put(K key, V value) {
        V shared = shared(value);
        synchronized (lock) {
            return inner.put(key, shared);
        }
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> all) {
        all.forEach(this::put);
    }

    @Override
    public V putIfAbsent(K key, V value) {
        V shared = shared(value);
        synchronized (lock) {
            return inner.putIfAbsent(key, shared);
        }
    }

    /** Works the value out without the lock. If two threads do so at once, both get the one that was first. */
    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> maker) {
        V value = get(key);
        if (value != null) {
            return value;
        }
        V made = maker.apply(key);
        if (made == null) {
            return null;
        }
        V shared = shared(made);
        V before = putIfAbsent(key, shared);
        return before == null ? shared : before;
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> change) {
        synchronized (lock) {
            return inner.computeIfPresent(key, (k, v) -> shared(change.apply(k, v)));
        }
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> change) {
        synchronized (lock) {
            return inner.compute(key, (k, v) -> shared(change.apply(k, v)));
        }
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> change) {
        synchronized (lock) {
            return inner.merge(key, shared(value), (a, b) -> shared(change.apply(a, b)));
        }
    }

    @Override
    public V remove(Object key) {
        synchronized (lock) {
            return inner.remove(key);
        }
    }

    @Override
    public boolean remove(Object key, Object value) {
        synchronized (lock) {
            return inner.remove(key, value);
        }
    }

    @Override
    public V replace(K key, V value) {
        V shared = shared(value);
        synchronized (lock) {
            return inner.replace(key, shared);
        }
    }

    @Override
    public boolean replace(K key, V before, V value) {
        V shared = shared(value);
        synchronized (lock) {
            return inner.replace(key, before, shared);
        }
    }

    @Override
    public void replaceAll(BiFunction<? super K, ? super V, ? extends V> change) {
        synchronized (lock) {
            inner.replaceAll((k, v) -> shared(change.apply(k, v)));
        }
    }

    @Override
    public void clear() {
        synchronized (lock) {
            inner.clear();
        }
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        copy().forEach(entry -> action.accept(entry.getKey(), entry.getValue()));
    }

    @Override
    public Set<K> keySet() {
        return new AbstractSet<>() {
            @Override
            public Iterator<K> iterator() {
                return new SharedCollection.CopyIterator<>(
                        copy().stream().map(Entry::getKey).iterator(), SharedMap.this::remove);
            }

            @Override
            public int size() {
                return SharedMap.this.size();
            }

            @Override
            public boolean contains(Object key) {
                return containsKey(key);
            }

            @Override
            public boolean remove(Object key) {
                synchronized (lock) {
                    return inner.keySet().remove(key);
                }
            }

            @Override
            public void clear() {
                SharedMap.this.clear();
            }
        };
    }

    @Override
    public Collection<V> values() {
        return new AbstractCollection<>() {
            @Override
            public Iterator<V> iterator() {
                Iterator<Entry<K, V>> entries = entrySet().iterator();
                return new Iterator<>() {
                    @Override
                    public boolean hasNext() {
                        return entries.hasNext();
                    }

                    @Override
                    public V next() {
                        return entries.next().getValue();
                    }

                    @Override
                    public void remove() {
                        entries.remove();
                    }
                };
            }

            @Override
            public int size() {
                return SharedMap.this.size();
            }

            @Override
            public void clear() {
                SharedMap.this.clear();
            }
        };
    }

    @Override
    public Set<Entry<K, V>> entrySet() {
        return new AbstractSet<>() {
            @Override
            public Iterator<Entry<K, V>> iterator() {
                return new SharedCollection.CopyIterator<>(
                        copy().iterator(), entry -> SharedMap.this.remove(entry.getKey()));
            }

            @Override
            public int size() {
                return SharedMap.this.size();
            }

            @Override
            public void clear() {
                SharedMap.this.clear();
            }
        };
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        Object theirs = other instanceof SharedMap<?, ?> shared ? shared.inner : other;
        synchronized (lock) {
            return inner.equals(theirs);
        }
    }

    @Override
    public int hashCode() {
        synchronized (lock) {
            return inner.hashCode();
        }
    }

    @Override
    public String toString() {
        return copy().toString();
    }
}
