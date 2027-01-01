package com.mintmachine.tweaks.threads;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * A waiting list for several threads, for a reader that goes through it and then clears it. Going through it takes
 * everything out, so {@link #clear()} does nothing: what other threads added meanwhile waits for the next round.
 */
public final class DrainedList<E> extends SharedList<E> {
    public DrainedList() {
        super(new ArrayList<>());
    }

    @Override
    public Iterator<E> iterator() {
        List<E> taken;
        synchronized (lock) {
            taken = new ArrayList<>(inner);
            inner.clear();
        }
        return taken.iterator();
    }

    @Override
    public void clear() {
        // see above
    }
}
