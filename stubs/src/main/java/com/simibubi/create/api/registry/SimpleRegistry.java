package com.simibubi.create.api.registry;

/** Stub of Create 6.0.10 (only the public signatures the mod uses). */
public interface SimpleRegistry<K, V> {
    void register(K object, V value);

    V get(K object);
}
