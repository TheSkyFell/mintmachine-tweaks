package com.mintmachine.tweaks.threads;

import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;

/**
 * The stand-in players Quark keeps for its feeding troughs, safe to use from several threads: two animals on different
 * threads never get the same one.
 *
 * <p>Quark looks for a free player ({@link #stream()}), makes one if there is none ({@link #add}), and takes it out of
 * the set once the animal has found a trough ({@link #remove}). Until then the player stays set aside for the thread
 * that asked. The idea is Tessellate's (MIT, TexBoobcat), see {@link TroughCache}.
 */
public final class TroughPlayers<E> extends AbstractSet<E> {
    private final Queue<E> free = new ConcurrentLinkedQueue<>();
    private final ThreadLocal<SetAside<E>> setAside = ThreadLocal.withInitial(SetAside::new);

    /** What one thread has asked for: a player, or that it is about to make one. */
    private static final class SetAside<E> {
        private E player;
        private boolean making;
    }

    @Override
    public Stream<E> stream() {
        SetAside<E> mine = setAside.get();
        if (mine.player == null) {
            mine.player = free.poll();
        }
        mine.making = mine.player == null;
        return Stream.ofNullable(mine.player);
    }

    @Override
    public boolean add(E player) {
        SetAside<E> mine = setAside.get();
        if (mine.making) {
            mine.making = false;
            mine.player = player;
            return true;
        }
        return free.add(player);
    }

    @Override
    public boolean remove(Object player) {
        SetAside<E> mine = setAside.get();
        if (player != null && mine.player == player) {
            mine.player = null;
            return true;
        }
        return free.remove(player);
    }

    @Override
    public Iterator<E> iterator() {
        return free.iterator();
    }

    @Override
    public int size() {
        return free.size();
    }
}
