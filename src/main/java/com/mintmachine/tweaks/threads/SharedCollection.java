package com.mintmachine.tweaks.threads;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Lets several threads use one plain collection. Every call holds the lock; going through it works on a copy, so that
 * nobody's loop breaks when another thread adds something. Code handed in (predicates, consumers) runs without the
 * lock: it may wait for the server thread, which may want this collection.
 */
class SharedCollection<E> implements Collection<E> {
    protected final Collection<E> inner;
    protected final Object lock = this;

    SharedCollection(Collection<E> inner) {
        this.inner = inner;
    }

    protected final List<E> copy() {
        synchronized (lock) {
            return new ArrayList<>(inner);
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
        return size() == 0;
    }

    @Override
    public boolean contains(Object o) {
        synchronized (lock) {
            return inner.contains(o);
        }
    }

    @Override
    public boolean containsAll(Collection<?> all) {
        synchronized (lock) {
            return inner.containsAll(all);
        }
    }

    @Override
    public boolean add(E e) {
        synchronized (lock) {
            return inner.add(e);
        }
    }

    @Override
    public boolean addAll(Collection<? extends E> all) {
        List<E> added = new ArrayList<>(all);
        synchronized (lock) {
            return inner.addAll(added);
        }
    }

    @Override
    public boolean remove(Object o) {
        synchronized (lock) {
            return inner.remove(o);
        }
    }

    @Override
    public boolean removeAll(Collection<?> all) {
        synchronized (lock) {
            return inner.removeAll(all);
        }
    }

    @Override
    public boolean retainAll(Collection<?> all) {
        synchronized (lock) {
            return inner.retainAll(all);
        }
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        Objects.requireNonNull(filter);
        boolean removed = false;
        for (E e : copy()) {
            if (filter.test(e)) {
                removed |= remove(e);
            }
        }
        return removed;
    }

    @Override
    public void clear() {
        synchronized (lock) {
            inner.clear();
        }
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        copy().forEach(action);
    }

    @Override
    public Stream<E> stream() {
        return copy().stream();
    }

    @Override
    public Spliterator<E> spliterator() {
        return copy().spliterator();
    }

    @Override
    public Object[] toArray() {
        return copy().toArray();
    }

    @Override
    public <T> T[] toArray(T[] array) {
        return copy().toArray(array);
    }

    @Override
    public Iterator<E> iterator() {
        return new CopyIterator<>(copy().iterator(), this::remove);
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        Object theirs = other instanceof SharedCollection<?> shared ? shared.inner : other;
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
        return Arrays.toString(toArray());
    }

    /** Goes through a copy; {@link #remove()} takes the element out of the real collection. */
    static final class CopyIterator<E> implements Iterator<E> {
        private final Iterator<E> copy;
        private final Consumer<E> remover;
        private E last;
        private boolean removable;

        CopyIterator(Iterator<E> copy, Consumer<E> remover) {
            this.copy = copy;
            this.remover = remover;
        }

        @Override
        public boolean hasNext() {
            return copy.hasNext();
        }

        @Override
        public E next() {
            last = copy.next();
            removable = true;
            return last;
        }

        @Override
        public void remove() {
            if (!removable) {
                throw new IllegalStateException();
            }
            removable = false;
            remover.accept(last);
        }
    }
}
