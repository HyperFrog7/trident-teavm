package org.teavm.classlib.java.util.concurrent.locks;

import org.teavm.interop.Async;
import org.teavm.interop.AsyncCallback;
import org.teavm.runtime.EventQueue;

public final class TLockSupport {
    private TLockSupport() {
    }

    public static void unpark(Thread thread) {
    }

    public static void park() {
    }

    public static void park(Object blocker) {
    }

    public static void parkNanos(long nanos) {
        if (nanos > 0) {
            parkNanosInternal(nanos);
        }
    }

    @Async
    private static native void parkNanosInternal(long nanos);

    private static void parkNanosInternal(long nanos, AsyncCallback<Void> callback) {
        long millis = Math.max(1L, nanos / 1000000L);
        EventQueue.offer(() -> callback.complete(null), System.currentTimeMillis() + millis);
    }

    public static void parkNanos(Object blocker, long nanos) {
        parkNanos(nanos);
    }

    public static void parkUntil(long deadline) {
        long nanos = (deadline - System.currentTimeMillis()) * 1000000L;
        if (nanos > 0) {
            parkNanosInternal(nanos);
        }
    }

    public static void parkUntil(Object blocker, long deadline) {
        parkUntil(deadline);
    }

    public static Object getBlocker(Thread thread) {
        return null;
    }

    public static void parkNanos(long nanos, java.util.function.BooleanSupplier condition) {
        while (!condition.getAsBoolean()) {
            yieldCurrent();
        }
    }

    @Async
    private static native void yieldCurrent();

    private static void yieldCurrent(AsyncCallback<Void> callback) {
        EventQueue.offer(() -> callback.complete(null));
    }
}
