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

import java.util.Collection;
import org.teavm.classlib.java.util.TAbstractSet;
import org.teavm.classlib.java.util.TCollection;
import org.teavm.classlib.java.util.TIterator;

public class TCopyOnWriteArraySet<E> extends TAbstractSet<E> {
    private final TCopyOnWriteArrayList<E> al;

    public TCopyOnWriteArraySet() {
        al = new TCopyOnWriteArrayList<>();
    }

    @SuppressWarnings("unchecked")
    public TCopyOnWriteArraySet(Collection<? extends E> c) {
        if ((Class<?>) c.getClass() == (Class<?>) TCopyOnWriteArraySet.class) {
            TCopyOnWriteArraySet<E> set = (TCopyOnWriteArraySet<E>) c;
            al = new TCopyOnWriteArrayList<>((E[]) set.al.toArray());
        } else {
            al = new TCopyOnWriteArrayList<>();
            for (E e : c) {
                al.addIfAbsent(e);
            }
        }
    }

    @Override
    public int size() {
        return al.size();
    }

    @Override
    public boolean isEmpty() {
        return al.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return al.contains(o);
    }

    @Override
    public Object[] toArray() {
        return al.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return al.toArray(a);
    }

    @Override
    public void clear() {
        al.clear();
    }

    @Override
    public TIterator<E> iterator() {
        return al.iterator();
    }

    @Override
    public boolean add(E e) {
        return al.addIfAbsent(e);
    }

    @Override
    public boolean containsAll(TCollection<?> c) {
        for (TIterator<?> it = c.iterator(); it.hasNext();) {
            if (!contains(it.next())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(TCollection<? extends E> c) {
        boolean changed = false;
        for (TIterator<? extends E> it = c.iterator(); it.hasNext();) {
            if (al.addIfAbsent(it.next())) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean remove(Object o) {
        return al.remove(o);
    }

    @Override
    public boolean removeAll(TCollection<?> c) {
        return al.removeAll(c);
    }

    @Override
    public boolean retainAll(TCollection<?> c) {
        return al.retainAll(c);
    }
}
