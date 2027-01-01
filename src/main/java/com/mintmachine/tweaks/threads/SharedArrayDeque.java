package com.mintmachine.tweaks.threads;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * An {@link ArrayDeque} for several threads, see {@link SharedCollection}; a subclass, because fields can have that very
 * type. The other methods of ArrayDeque end in the ones here.
 */
final class SharedArrayDeque<E> extends ArrayDeque<E> {
    SharedArrayDeque(Collection<? extends E> first) {
        super(Math.max(16, first.size() + 1));
        first.forEach(super::addLast);
    }

    private synchronized List<E> copy() {
        List<E> copy = new ArrayList<>(super.size());
        for (Iterator<E> it = super.iterator(); it.hasNext(); ) {
            copy.add(it.next());
        }
        return copy;
    }

    @Override
    public synchronized void addFirst(E e) {
        super.addFirst(e);
    }

    @Override
    public synchronized void addLast(E e) {
        super.addLast(e);
    }

    @Override
    public boolean addAll(Collection<? extends E> all) {
        all.forEach(this::addLast);
        return !all.isEmpty();
    }

    @Override
    public synchronized E pollFirst() {
        return super.pollFirst();
    }

    @Override
    public synchronized E pollLast() {
        return super.pollLast();
    }

    @Override
    public E removeFirst() {
        return present(pollFirst());
    }

    @Override
    public E removeLast() {
        return present(pollLast());
    }

    private static <E> E present(E e) {
        if (e == null) {
            throw new NoSuchElementException();
        }
        return e;
    }

    @Override
    public synchronized E peekFirst() {
        return super.peekFirst();
    }

    @Override
    public synchronized E peekLast() {
        return super.peekLast();
    }

    @Override
    public E getFirst() {
        return present(peekFirst());
    }

    @Override
    public E getLast() {
        return present(peekLast());
    }

    @Override
    public synchronized boolean removeFirstOccurrence(Object o) {
        return super.removeFirstOccurrence(o);
    }

    @Override
    public synchronized boolean removeLastOccurrence(Object o) {
        return super.removeLastOccurrence(o);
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

    @Override
    public synchronized boolean contains(Object o) {
        return super.contains(o);
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        boolean removed = false;
        for (E e : copy()) {
            if (filter.test(e)) {
                removed |= removeFirstOccurrence(e);
            }
        }
        return removed;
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
    public Object[] toArray() {
        return copy().toArray();
    }

    @Override
    public <T> T[] toArray(T[] array) {
        return copy().toArray(array);
    }

    @Override
    public Iterator<E> iterator() {
        return new SharedCollection.CopyIterator<>(copy().iterator(), this::removeFirstOccurrence);
    }

    @Override
    public Iterator<E> descendingIterator() {
        List<E> copy = copy();
        Collections.reverse(copy);
        return new SharedCollection.CopyIterator<>(copy.iterator(), this::removeLastOccurrence);
    }

    @Override
    public ArrayDeque<E> clone() {
        return new SharedArrayDeque<>(copy());
    }
}
