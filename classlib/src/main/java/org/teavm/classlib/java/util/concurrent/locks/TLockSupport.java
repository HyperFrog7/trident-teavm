package org.teavm.classlib.java.util.concurrent.locks;

import java.util.IdentityHashMap;
import java.util.Map;
import org.teavm.classlib.java.lang.TThread;
import org.teavm.classlib.java.lang.TThreadInterruptHandler;
import org.teavm.interop.Async;
import org.teavm.interop.AsyncCallback;
import org.teavm.runtime.EventQueue;

public final class TLockSupport {
    private static final Map<Object, Parker> PARKERS = new IdentityHashMap<>();

    private TLockSupport() {
    }

    private static final class Parker {
        boolean permit;
        TThread thread;
        AsyncCallback<Void> callback;
        int timerId = -1;
    }

    private static Parker parker(final Object thread) {
        return PARKERS.computeIfAbsent(thread, ignored -> new Parker());
    }

    public static void unpark(final Thread thread) {
        if (thread == null) {
            return;
        }
        Parker parker = parker(thread);
        if (parker.callback != null) {
            completeLater(parker);
        } else {
            parker.permit = true;
        }
    }

    public static void park() {
        TThread current = TThread.currentThread();
        Parker parker = parker(current);
        if (parker.permit) {
            parker.permit = false;
            return;
        }
        parkInternal(parker);
    }

    @Async
    private static native void parkInternal(Parker parker);

    private static void parkInternal(final Parker parker, final AsyncCallback<Void> callback) {
        if (parker.permit) {
            parker.permit = false;
            callback.complete(null);
            return;
        }
        if (parker.callback != null) {
            // A second park on the same thread resumes the previous one rather than losing it.
            completeLater(parker);
            EventQueue.offer(() -> parkInternal(parker, callback));
            return;
        }
        TThread current = TThread.currentThread();
        parker.thread = current;
        parker.callback = callback;
        parker.timerId = -1;
        current.interruptHandler = new TThreadInterruptHandler() {
            @Override
            public void interrupted() {
                completeLater(parker);
            }
        };
    }

    public static void park(final Object blocker) {
        park();
    }

    public static void parkNanos(final long nanos) {
        if (nanos <= 0) {
            return;
        }
        TThread current = TThread.currentThread();
        Parker parker = parker(current);
        if (parker.permit) {
            parker.permit = false;
            return;
        }
        parkNanosInternal(parker, Math.max(1L, (nanos + 999_999L) / 1_000_000L));
    }

    @Async
    private static native void parkNanosInternal(Parker parker, long millis);

    private static void parkNanosInternal(final Parker parker, final long millis,
            final AsyncCallback<Void> callback) {
        if (parker.permit) {
            parker.permit = false;
            callback.complete(null);
            return;
        }
        if (parker.callback != null) {
            completeLater(parker);
            EventQueue.offer(() -> parkNanosInternal(parker, millis, callback));
            return;
        }
        TThread current = TThread.currentThread();
        parker.thread = current;
        parker.callback = callback;
        parker.timerId = EventQueue.offer(() -> complete(parker),
                System.currentTimeMillis() + millis);
        current.interruptHandler = new TThreadInterruptHandler() {
            @Override
            public void interrupted() {
                completeLater(parker);
            }
        };
    }

    private static void completeLater(final Parker parker) {
        EventQueue.offer(() -> complete(parker));
    }

    private static void complete(final Parker parker) {
        AsyncCallback<Void> callback = parker.callback;
        if (callback == null) {
            return;
        }
        parker.callback = null;
        if (parker.timerId >= 0) {
            EventQueue.kill(parker.timerId);
            parker.timerId = -1;
        }
        TThread thread = parker.thread;
        parker.thread = null;
        if (thread != null) {
            thread.interruptHandler = null;
        }
        callback.complete(null);
    }

    public static void parkNanos(final Object blocker, final long nanos) {
        parkNanos(nanos);
    }

    public static void parkUntil(final long deadline) {
        long nanos = (deadline - System.currentTimeMillis()) * 1000000L;
        if (nanos > 0) {
            parkNanos(nanos);
        }
    }

    public static void parkUntil(final Object blocker, final long deadline) {
        parkUntil(deadline);
    }

    public static Object getBlocker(final Thread thread) {
        return null;
    }

    public static void parkNanos(final long nanos, final java.util.function.BooleanSupplier condition) {
        while (!condition.getAsBoolean()) {
            yieldCurrent();
        }
    }

    @Async
    private static native void yieldCurrent();

    private static void yieldCurrent(final AsyncCallback<Void> callback) {
        EventQueue.offer(() -> callback.complete(null));
    }
}
