package org.teavm.classlib.java.util.concurrent;

import java.util.concurrent.Callable;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import org.teavm.classlib.java.lang.TRunnable;

public final class TExecutors {
    private TExecutors() {
    }

    private static class DirectExecutorService extends TAbstractExecutorService {
        private boolean shutdown;

        @Override
        public void execute(TRunnable command) {
            command.run();
        }

        @Override
        public void shutdown() {
            shutdown = true;
        }

        @Override
        public java.util.List<TRunnable> shutdownNow() {
            shutdown = true;
            return new java.util.ArrayList<>();
        }

        @Override
        public boolean isShutdown() {
            return shutdown;
        }

        @Override
        public boolean isTerminated() {
            return shutdown;
        }

        @Override
        public boolean awaitTermination(long timeout, TimeUnit unit) {
            return true;
        }
    }

    private static final class DirectScheduledExecutorService extends DirectExecutorService
            implements TScheduledExecutorService {
        @Override
        public <V> TScheduledFuture<V> schedule(Callable<V> callable, long delay, TimeUnit unit) {
            TFutureTask<V> task = new TFutureTask<>(callable);
            task.run();
            return new CompletedScheduledFuture<>(task);
        }

        @Override
        public TScheduledFuture<?> schedule(TRunnable command, long delay, TimeUnit unit) {
            command.run();
            return new CompletedScheduledFuture<>(new TFutureTask<>(() -> null));
        }

        @Override
        public TScheduledFuture<?> scheduleAtFixedRate(TRunnable command, long initialDelay, long period, TimeUnit unit) {
            return schedule(command, initialDelay, unit);
        }

        @Override
        public TScheduledFuture<?> scheduleWithFixedDelay(TRunnable command, long initialDelay, long delay, TimeUnit unit) {
            return schedule(command, initialDelay, unit);
        }
    }

    private static final class CompletedScheduledFuture<V> implements TScheduledFuture<V> {
        private final TFutureTask<V> task;

        CompletedScheduledFuture(TFutureTask<V> task) {
            this.task = task;
        }

        @Override public boolean cancel(boolean mayInterruptIfRunning) { return task.cancel(mayInterruptIfRunning); }
        @Override public boolean isCancelled() { return task.isCancelled(); }
        @Override public boolean isDone() { return task.isDone(); }
        @Override public V get() throws java.util.concurrent.ExecutionException, InterruptedException { return task.get(); }
        @Override public V get(long timeout, TimeUnit unit) throws java.util.concurrent.ExecutionException, InterruptedException, java.util.concurrent.TimeoutException { return task.get(); }
        @Override public long getDelay(TimeUnit unit) { return 0; }
        @Override public int compareTo(TDelayed other) { return 0; }
    }

    public static TExecutorService newCachedThreadPool(ThreadFactory threadFactory) {
        return new DirectExecutorService();
    }

    public static TExecutorService newCachedThreadPool() {
        return new DirectExecutorService();
    }

    public static TExecutorService newFixedThreadPool(int nThreads) {
        return new DirectExecutorService();
    }

    public static TExecutorService newFixedThreadPool(int nThreads, ThreadFactory threadFactory) {
        return new DirectExecutorService();
    }

    public static TExecutorService newSingleThreadExecutor() {
        return new DirectExecutorService();
    }

    public static TExecutorService newSingleThreadExecutor(ThreadFactory threadFactory) {
        return new DirectExecutorService();
    }

    public static TScheduledExecutorService newSingleThreadScheduledExecutor(ThreadFactory threadFactory) {
        return new DirectScheduledExecutorService();
    }

    public static TScheduledExecutorService newSingleThreadScheduledExecutor() {
        return new DirectScheduledExecutorService();
    }

    public static TScheduledExecutorService newScheduledThreadPool(int corePoolSize) {
        return new DirectScheduledExecutorService();
    }

    public static TScheduledExecutorService newScheduledThreadPool(int corePoolSize, ThreadFactory threadFactory) {
        return new DirectScheduledExecutorService();
    }

    public static TExecutorService newDirectExecutorService() {
        return new DirectExecutorService();
    }

    public static <T> java.util.concurrent.Callable<T> callable(TRunnable runnable, T result) {
        if (runnable == null) {
            throw new NullPointerException();
        }
        return () -> {
            runnable.run();
            return result;
        };
    }

    public static java.util.concurrent.Callable<Object> callable(TRunnable runnable) {
        return callable(runnable, null);
    }

    public static ThreadFactory defaultThreadFactory() {
        return r -> new Thread(r);
    }
}
