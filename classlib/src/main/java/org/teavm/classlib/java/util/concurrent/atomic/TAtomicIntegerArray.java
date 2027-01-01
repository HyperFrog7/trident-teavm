package org.teavm.classlib.java.util.concurrent.atomic;

import java.io.Serializable;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;

public class TAtomicIntegerArray implements Serializable {
    private final int[] array;

    public TAtomicIntegerArray(int length) {
        array = new int[length];
    }

    public TAtomicIntegerArray(int[] array) {
        this.array = array.clone();
    }

    public final int length() {
        return array.length;
    }

    public final int get(int index) {
        return array[index];
    }

    public final void set(int index, int value) {
        array[index] = value;
    }

    public final void lazySet(int index, int value) {
        array[index] = value;
    }

    public final int getAndSet(int index, int value) {
        int previous = array[index];
        array[index] = value;
        return previous;
    }

    public final boolean compareAndSet(int index, int expect, int update) {
        if (array[index] == expect) {
            array[index] = update;
            return true;
        }
        return false;
    }

    public final boolean weakCompareAndSet(int index, int expect, int update) {
        return compareAndSet(index, expect, update);
    }

    public final int getAndIncrement(int index) {
        return array[index]++;
    }

    public final int getAndDecrement(int index) {
        return array[index]--;
    }

    public final int getAndAdd(int index, int delta) {
        int previous = array[index];
        array[index] = previous + delta;
        return previous;
    }

    public final int incrementAndGet(int index) {
        return ++array[index];
    }

    public final int decrementAndGet(int index) {
        return --array[index];
    }

    public final int addAndGet(int index, int delta) {
        return array[index] += delta;
    }

    public final int getAndUpdate(int index, IntUnaryOperator updateFunction) {
        int previous = array[index];
        array[index] = updateFunction.applyAsInt(previous);
        return previous;
    }

    public final int updateAndGet(int index, IntUnaryOperator updateFunction) {
        return array[index] = updateFunction.applyAsInt(array[index]);
    }

    public final int getAndAccumulate(int index, int x, IntBinaryOperator accumulatorFunction) {
        int previous = array[index];
        array[index] = accumulatorFunction.applyAsInt(previous, x);
        return previous;
    }

    public final int accumulateAndGet(int index, int x, IntBinaryOperator accumulatorFunction) {
        return array[index] = accumulatorFunction.applyAsInt(array[index], x);
    }

    @Override
    public String toString() {
        return java.util.Arrays.toString(array);
    }
}
