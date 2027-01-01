package com.mintmachine.tweaks.threads;

import java.util.Set;

/** A set for several threads, see {@link SharedCollection}. */
class SharedSet<E> extends SharedCollection<E> implements Set<E> {
    SharedSet(Set<E> inner) {
        super(inner);
    }
}
