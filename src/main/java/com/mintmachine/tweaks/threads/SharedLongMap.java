package com.mintmachine.tweaks.threads;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

/** A {@link Long2ObjectOpenHashMap} whose single calls are safe from several threads; going through it is not. */
final class SharedLongMap<V> extends Long2ObjectOpenHashMap<V> {
    SharedLongMap(Long2ObjectMap<V> first) {
        super(first);
    }

    @Override
    public synchronized V get(long key) {
        return super.get(key);
    }

    @Override
    public synchronized V getOrDefault(long key, V other) {
        return super.getOrDefault(key, other);
    }

    @Override
    public synchronized boolean containsKey(long key) {
        return super.containsKey(key);
    }

    @Override
    public synchronized V put(long key, V value) {
        return super.put(key, value);
    }

    @Override
    public synchronized V putIfAbsent(long key, V value) {
        return super.putIfAbsent(key, value);
    }

    @Override
    public synchronized V remove(long key) {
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
