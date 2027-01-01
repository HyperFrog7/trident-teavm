/*
 *  Copyright 2026 Trident contributors.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.teavm.classlib.java.util.concurrent;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Queue;
import org.teavm.classlib.PlatformDetector;
import org.teavm.classlib.java.lang.TInterruptedException;
import org.teavm.classlib.java.lang.TThread;
import org.teavm.classlib.java.lang.TThreadInterruptHandler;
import org.teavm.classlib.java.util.TAbstractQueue;
import org.teavm.classlib.java.util.TCollection;
import org.teavm.classlib.java.util.TIterator;
import org.teavm.interop.Async;
import org.teavm.interop.AsyncCallback;
import org.teavm.platform.Platform;
import org.teavm.platform.PlatformRunnable;
import org.teavm.runtime.EventQueue;

public class TLinkedBlockingQueue<E> extends TAbstractQueue<E> implements TBlockingQueue<E> {
    private final ArrayDeque<E> items = new ArrayDeque<>();
    private final int capacity;
    private Queue<TArrayBlockingQueue.WaitHandler> waitHandlers;

    public TLinkedBlockingQueue() {
        this(Integer.MAX_VALUE);
    }

    public TLinkedBlockingQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException();
        }
        this.capacity = capacity;
    }

    public TLinkedBlockingQueue(Collection<? extends E> c) {
        this(Integer.MAX_VALUE);
        for (E e : c) {
            add(Objects.requireNonNull(e));
        }
    }

    @Override
    public int size() {
        return items.size();
    }

    @Override
    public int remainingCapacity() {
        return capacity - items.size();
    }

    @Override
    public void put(E e) throws InterruptedException {
        Objects.requireNonNull(e);
        while (items.size() == capacity) {
            waitForChange(0);
        }
        items.addLast(e);
        notifyChange();
    }

    @Override
    public boolean offer(E e, long timeout, TTimeUnit unit) throws InterruptedException {
        Objects.requireNonNull(e);
        long timeLimit = System.currentTimeMillis() + unit.toMillis(timeout);
        while (items.size() == capacity) {
            if (!waitForChange(timeLimit)) {
                return false;
            }
        }
        items.addLast(e);
        notifyChange();
        return true;
    }

    @Override
    public boolean offer(E e) {
        Objects.requireNonNull(e);
        if (items.size() == capacity) {
            return false;
        }
        items.addLast(e);
        notifyChange();
        return true;
    }

    @Override
    public boolean add(E e) {
        if (!offer(e)) {
            throw new IllegalStateException("Queue full");
        }
        return true;
    }

    @Override
    public E take() throws InterruptedException {
        while (items.isEmpty()) {
            waitForChange(0);
        }
        E result = items.removeFirst();
        notifyChange();
        return result;
    }

    @Override
    public E poll(long timeout, TTimeUnit unit) throws InterruptedException {
        long timeLimit = System.currentTimeMillis() + unit.toMillis(timeout);
        while (items.isEmpty()) {
            if (!waitForChange(timeLimit)) {
                return null;
            }
        }
        E result = items.removeFirst();
        notifyChange();
        return result;
    }

    @Override
    public E poll() {
        if (items.isEmpty()) {
            return null;
        }
        E result = items.removeFirst();
        notifyChange();
        return result;
    }

    @Override
    public E peek() {
        return items.peekFirst();
    }

    @Override
    public E element() {
        E result = items.peekFirst();
        if (result == null) {
            throw new NoSuchElementException();
        }
        return result;
    }

    @Override
    public boolean remove(Object o) {
        boolean removed = items.remove(o);
        if (removed) {
            notifyChange();
        }
        return removed;
    }

    @Override
    public boolean contains(Object o) {
        return items.contains(o);
    }

    @Override
    public Object[] toArray() {
        return items.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return items.toArray(a);
    }

    @Override
    public void clear() {
        if (!items.isEmpty()) {
            items.clear();
            notifyChange();
        }
    }

    @Override
    public int drainTo(TCollection<? super E> c) {
        return drainTo(c, Integer.MAX_VALUE);
    }

    @Override
    public int drainTo(TCollection<? super E> c, int maxElements) {
        if (c == this) {
            throw new IllegalArgumentException();
        }
        Objects.requireNonNull(c);
        int count = 0;
        while (count < maxElements && !items.isEmpty()) {
            c.add(items.removeFirst());
            ++count;
        }
        if (count > 0) {
            notifyChange();
        }
        return count;
    }

    @Override
    public TIterator<E> iterator() {
        final Object[] snapshot = items.toArray();
        return new TIterator<E>() {
            private int index;

            @Override
            public boolean hasNext() {
                return index < snapshot.length;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                if (index >= snapshot.length) {
                    throw new NoSuchElementException();
                }
                return (E) snapshot[index++];
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    private void notifyChange() {
        if (waitHandlers == null) {
            return;
        }
        while (!waitHandlers.isEmpty()) {
            TArrayBlockingQueue.WaitHandler handler = waitHandlers.remove();
            if (PlatformDetector.isLowLevel() || PlatformDetector.isWebAssemblyGC()) {
                EventQueue.offer(handler::changed);
            } else {
                Platform.postpone(handler::changed);
            }
        }
        waitHandlers = null;
    }

    @Async
    private native Boolean waitForChange(long timeLimit) throws InterruptedException;

    private void waitForChange(long timeLimit, AsyncCallback<Boolean> callback) {
        if (waitHandlers == null) {
            waitHandlers = new ArrayDeque<>();
        }
        TArrayBlockingQueue.WaitHandler handler = new TArrayBlockingQueue.WaitHandler(callback);
        waitHandlers.add(handler);
        if (timeLimit > 0) {
            int timeout = Math.max(0, (int) (timeLimit - System.currentTimeMillis()));
            handler.timerId = PlatformDetector.isLowLevel() || PlatformDetector.isWebAssemblyGC()
                    ? EventQueue.offer(handler, timeLimit)
                    : Platform.schedule(handler, timeout);
        } else {
            handler.timerId = -1;
        }
        TThread.currentThread().interruptHandler = handler;
    }
}
