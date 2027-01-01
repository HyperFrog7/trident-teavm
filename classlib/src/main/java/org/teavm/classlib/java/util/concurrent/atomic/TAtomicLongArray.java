package org.teavm.classlib.java.util.concurrent.atomic;

import java.io.Serializable;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;

public class TAtomicLongArray implements Serializable {
    private final long[] array;

    public TAtomicLongArray(int length) {
        array = new long[length];
    }

    public TAtomicLongArray(long[] array) {
        this.array = array.clone();
    }

    public final int length() {
        return array.length;
    }

    public final long get(int index) {
        return array[index];
    }

    public final void set(int index, long value) {
        array[index] = value;
    }

    public final void lazySet(int index, long value) {
        array[index] = value;
    }

    public final long getAndSet(int index, long value) {
        long previous = array[index];
        array[index] = value;
        return previous;
    }

    public final boolean compareAndSet(int index, long expect, long update) {
        if (array[index] == expect) {
            array[index] = update;
            return true;
        }
        return false;
    }

    public final boolean weakCompareAndSet(int index, long expect, long update) {
        return compareAndSet(index, expect, update);
    }

    public final long getAndIncrement(int index) {
        return array[index]++;
    }

    public final long getAndDecrement(int index) {
        return array[index]--;
    }

    public final long getAndAdd(int index, long delta) {
        long previous = array[index];
        array[index] = previous + delta;
        return previous;
    }

    public final long incrementAndGet(int index) {
        return ++array[index];
    }

    public final long decrementAndGet(int index) {
        return --array[index];
    }

    public final long addAndGet(int index, long delta) {
        return array[index] += delta;
    }

    public final long getAndUpdate(int index, LongUnaryOperator updateFunction) {
        long previous = array[index];
        array[index] = updateFunction.applyAsLong(previous);
        return previous;
    }

    public final long updateAndGet(int index, LongUnaryOperator updateFunction) {
        return array[index] = updateFunction.applyAsLong(array[index]);
    }

    public final long getAndAccumulate(int index, long x, LongBinaryOperator accumulatorFunction) {
        long previous = array[index];
        array[index] = accumulatorFunction.applyAsLong(previous, x);
        return previous;
    }

    public final long accumulateAndGet(int index, long x, LongBinaryOperator accumulatorFunction) {
        return array[index] = accumulatorFunction.applyAsLong(array[index], x);
    }

    @Override
    public String toString() {
        return java.util.Arrays.toString(array);
    }
}
