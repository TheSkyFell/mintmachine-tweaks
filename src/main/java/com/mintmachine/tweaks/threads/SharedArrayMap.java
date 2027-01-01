package com.mintmachine.tweaks.threads;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;

import java.util.Map;
import java.util.function.Function;

/** An {@link Object2ObjectArrayMap} whose single calls are safe from several threads; going through it is not. */
final class SharedArrayMap<K, V> extends Object2ObjectArrayMap<K, V> {
    SharedArrayMap(Map<K, V> first) {
        super(first);
    }

    @Override
    public synchronized V get(Object key) {
        return super.get(key);
    }

    @Override
    public synchronized V getOrDefault(Object key, V other) {
        return super.getOrDefault(key, other);
    }

    @Override
    public synchronized boolean containsKey(Object key) {
        return super.containsKey(key);
    }

    @Override
    public synchronized V put(K key, V value) {
        return super.put(key, value);
    }

    @Override
    public synchronized V putIfAbsent(K key, V value) {
        return super.putIfAbsent(key, value);
    }

    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> maker) {
        V value = get(key);
        if (value != null) {
            return value;
        }
        V made = maker.apply(key);
        V before = made == null ? null : putIfAbsent(key, made);
        return before == null ? made : before;
    }

    @Override
    public synchronized V remove(Object key) {
        return super.remove(key);
    }

    @Override
    public synchronized int size() {
        return super.size();
    }

    @Override
    public synchronized boolean isEmpty() {
        return super.isEmpty();
    }

    @Override
    public synchronized void clear() {
        super.clear();
    }
}
