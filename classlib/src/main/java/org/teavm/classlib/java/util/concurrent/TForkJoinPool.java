package org.teavm.classlib.java.util.concurrent;

import java.util.concurrent.TimeUnit;
import org.teavm.classlib.java.lang.TRunnable;

public class TForkJoinPool extends TAbstractExecutorService {
    public interface ForkJoinWorkerThreadFactory {
        TForkJoinWorkerThread newThread(TForkJoinPool pool);
    }

    private final int parallelism;
    private final ForkJoinWorkerThreadFactory factory;
    private final Thread.UncaughtExceptionHandler handler;
    private boolean shutdown;

    public TForkJoinPool(int parallelism) {
        this(parallelism, pool -> new TForkJoinWorkerThread(pool), null, false);
    }

    public TForkJoinPool(int parallelism, ForkJoinWorkerThreadFactory factory,
            Thread.UncaughtExceptionHandler handler, boolean asyncMode) {
        this.parallelism = parallelism;
        this.factory = factory;
        this.handler = handler;
    }

    @Override
    public void execute(TRunnable task) {
        if (shutdown) {
            throw new java.util.concurrent.RejectedExecutionException();
        }
        task.run();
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

    public int getParallelism() {
        return parallelism;
    }

    public int getPoolSize() {
        return 0;
    }

    public int getActiveThreadCount() {
        return 0;
    }

    public long getStealCount() {
        return 0;
    }

    public void awaitQuiescence(long timeout, TimeUnit unit) {
    }
}
