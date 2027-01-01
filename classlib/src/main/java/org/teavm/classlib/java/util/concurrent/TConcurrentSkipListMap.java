package org.teavm.classlib.java.util.concurrent;

import org.teavm.classlib.java.util.TComparator;
import org.teavm.classlib.java.util.TTreeMap;

public class TConcurrentSkipListMap<K, V> extends TTreeMap<K, V> implements TConcurrentNavigableMap<K, V> {
    public TConcurrentSkipListMap() {
    }

    public TConcurrentSkipListMap(TComparator<? super K> comparator) {
        super(comparator);
    }

    @Override
    public V putIfAbsent(K key, V value) {
        V existing = get(key);
        if (existing == null) {
            put(key, value);
        }
        return existing;
    }

    @Override
    public boolean remove(Object key, Object value) {
        V existing = get(key);
        if (existing == null ? value != null : !existing.equals(value)) {
            return false;
        }
        remove(key);
        return true;
    }

    @Override
    public boolean replace(K key, V oldValue, V newValue) {
        V existing = get(key);
        if (existing == null ? oldValue != null : !existing.equals(oldValue)) {
            return false;
        }
        put(key, newValue);
        return true;
    }

    @Override
    public V replace(K key, V value) {
        return containsKey(key) ? put(key, value) : null;
    }
}
