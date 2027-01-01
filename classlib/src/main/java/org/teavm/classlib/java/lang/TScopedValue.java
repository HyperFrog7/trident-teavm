package org.teavm.classlib.java.lang;

import java.util.NoSuchElementException;
import java.util.function.Supplier;

public final class TScopedValue<T> {
    private boolean bound;
    private T value;

    private TScopedValue() {
    }

    public static <T> TScopedValue<T> newInstance() {
        return new TScopedValue<>();
    }

    public boolean isBound() {
        return bound;
    }

    public T get() {
        if (!bound) {
            throw new NoSuchElementException();
        }
        return value;
    }

    public T orElse(T other) {
        return bound ? value : other;
    }

    public T orElseThrow(Supplier<? extends RuntimeException> exceptionSupplier) {
        if (!bound) {
            throw exceptionSupplier.get();
        }
        return value;
    }

    public static <T> Carrier where(TScopedValue<T> key, T value) {
        Carrier carrier = new Carrier();
        carrier.put(key, value);
        return carrier;
    }

    public interface CallableOp<R, X extends Throwable> {
        R call() throws X;
    }

    public static final class Carrier {
        private final java.util.ArrayList<TScopedValue<?>> keys = new java.util.ArrayList<>();
        private final java.util.ArrayList<Object> values = new java.util.ArrayList<>();

        private Carrier() {
        }

        public <T> Carrier where(TScopedValue<T> key, T value) {
            Carrier next = new Carrier();
            next.keys.addAll(keys);
            next.values.addAll(values);
            next.put(key, value);
            return next;
        }

        private <T> void put(TScopedValue<T> key, T value) {
            keys.add(key);
            values.add(value);
        }

        private Object[] bind() {
            Object[] previous = new Object[keys.size() * 2];
            for (int i = 0; i < keys.size(); i++) {
                TScopedValue<?> key = keys.get(i);
                previous[i * 2] = key.bound;
                previous[i * 2 + 1] = key.value;
                set(key, values.get(i));
            }
            return previous;
        }

        @SuppressWarnings("unchecked")
        private void restore(Object[] previous) {
            for (int i = keys.size() - 1; i >= 0; i--) {
                TScopedValue<Object> key = (TScopedValue<Object>) (Object) keys.get(i);
                key.bound = (Boolean) previous[i * 2];
                key.value = previous[i * 2 + 1];
            }
        }

        @SuppressWarnings("unchecked")
        private <T> void set(TScopedValue<T> key, Object value) {
            key.bound = true;
            key.value = (T) value;
        }

        public void run(Runnable op) {
            Object[] previous = bind();
            try {
                op.run();
            } finally {
                restore(previous);
            }
        }

        public <R, X extends Throwable> R call(CallableOp<R, X> op) throws X {
            Object[] previous = bind();
            try {
                return op.call();
            } finally {
                restore(previous);
            }
        }

        public <R> R get(Supplier<R> op) {
            Object[] previous = bind();
            try {
                return op.get();
            } finally {
                restore(previous);
            }
        }
    }
}
