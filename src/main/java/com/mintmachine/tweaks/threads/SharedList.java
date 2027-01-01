package com.mintmachine.tweaks.threads;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.function.UnaryOperator;

/** A list for several threads, see {@link SharedCollection}. Its list iterator and parts are copies. */
class SharedList<E> extends SharedCollection<E> implements List<E> {
    private final List<E> list;

    SharedList(List<E> inner) {
        super(inner);
        list = inner;
    }

    @Override
    public E get(int index) {
        synchronized (lock) {
            return list.get(index);
        }
    }

    @Override
    public E set(int index, E e) {
        synchronized (lock) {
            return list.set(index, e);
        }
    }

    @Override
    public void add(int index, E e) {
        synchronized (lock) {
            list.add(index, e);
        }
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> all) {
        synchronized (lock) {
            return list.addAll(index, all);
        }
    }

    @Override
    public E remove(int index) {
        synchronized (lock) {
            return list.remove(index);
        }
    }

    @Override
    public int indexOf(Object o) {
        synchronized (lock) {
            return list.indexOf(o);
        }
    }

    @Override
    public int lastIndexOf(Object o) {
        synchronized (lock) {
            return list.lastIndexOf(o);
        }
    }

    @Override
    public void sort(Comparator<? super E> order) {
        synchronized (lock) {
            list.sort(order);
        }
    }

    @Override
    public void replaceAll(UnaryOperator<E> change) {
        synchronized (lock) {
            list.replaceAll(change);
        }
    }

    @Override
    public ListIterator<E> listIterator() {
        return copy().listIterator();
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        return copy().listIterator(index);
    }

    @Override
    public List<E> subList(int from, int to) {
        return copy().subList(from, to);
    }
}
