package org.teavm.classlib.java.util.concurrent.atomic;

import java.io.Serializable;
import java.util.function.BinaryOperator;
import java.util.function.UnaryOperator;

public class TAtomicReferenceArray<E> implements Serializable {
    private final Object[] array;

    public TAtomicReferenceArray(int length) {
        array = new Object[length];
    }

    public TAtomicReferenceArray(E[] array) {
        this.array = array.clone();
    }

    public final int length() {
        return array.length;
    }

    @SuppressWarnings("unchecked")
    public final E get(int index) {
        return (E) array[index];
    }

    public final void set(int index, E newValue) {
        array[index] = newValue;
    }

    public final void lazySet(int index, E newValue) {
        array[index] = newValue;
    }

    @SuppressWarnings("unchecked")
    public final E getAndSet(int index, E newValue) {
        E previous = (E) array[index];
        array[index] = newValue;
        return previous;
    }

    public final boolean compareAndSet(int index, E expect, E update) {
        if (array[index] == expect) {
            array[index] = update;
            return true;
        }
        return false;
    }

    public final boolean weakCompareAndSet(int index, E expect, E update) {
        return compareAndSet(index, expect, update);
    }

    @SuppressWarnings("unchecked")
    public final E compareAndExchange(int index, E expected, E newValue) {
        E current = (E) array[index];
        if (current == expected) {
            array[index] = newValue;
        }
        return current;
    }

    public final E compareAndExchangeAcquire(int index, E expected, E newValue) {
        return compareAndExchange(index, expected, newValue);
    }

    public final E compareAndExchangeRelease(int index, E expected, E newValue) {
        return compareAndExchange(index, expected, newValue);
    }

    public final boolean weakCompareAndSetPlain(int index, E expect, E update) {
        return compareAndSet(index, expect, update);
    }

    public final boolean weakCompareAndSetAcquire(int index, E expect, E update) {
        return compareAndSet(index, expect, update);
    }

    public final boolean weakCompareAndSetRelease(int index, E expect, E update) {
        return compareAndSet(index, expect, update);
    }

    public final boolean compareAndSetPlain(int index, E expect, E update) {
        return compareAndSet(index, expect, update);
    }

    @SuppressWarnings("unchecked")
    public final E getAndUpdate(int index, UnaryOperator<E> updateFunction) {
        E previous = (E) array[index];
        array[index] = updateFunction.apply(previous);
        return previous;
    }

    @SuppressWarnings("unchecked")
    public final E updateAndGet(int index, UnaryOperator<E> updateFunction) {
        E value = updateFunction.apply((E) array[index]);
        array[index] = value;
        return value;
    }

    @SuppressWarnings("unchecked")
    public final E getAndAccumulate(int index, E x, BinaryOperator<E> accumulatorFunction) {
        E previous = (E) array[index];
        array[index] = accumulatorFunction.apply(previous, x);
        return previous;
    }

    @SuppressWarnings("unchecked")
    public final E accumulateAndGet(int index, E x, BinaryOperator<E> accumulatorFunction) {
        E value = accumulatorFunction.apply((E) array[index], x);
        array[index] = value;
        return value;
    }

    @Override
    public String toString() {
        return java.util.Arrays.toString(array);
    }
}
