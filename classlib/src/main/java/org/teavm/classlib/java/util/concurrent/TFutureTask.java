package org.teavm.classlib.java.util.concurrent;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.teavm.classlib.java.lang.TRunnable;

public class TFutureTask<V> implements TRunnable, TFuture<V> {
    private final Callable<V> callable;
    private boolean done;
    private boolean cancelled;
    private V result;
    private Throwable failure;

    public TFutureTask(Callable<V> callable) {
        this.callable = callable;
    }

    public TFutureTask(TRunnable runnable, V result) {
        this.callable = () -> {
            runnable.run();
            return result;
        };
    }

    @Override
    public void run() {
        if (done) {
            return;
        }
        try {
            result = callable.call();
        } catch (Throwable throwable) {
            failure = throwable;
        } finally {
            done = true;
        }
    }

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        if (done) {
            return false;
        }
        cancelled = true;
        done = true;
        return true;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public V get() throws InterruptedException, ExecutionException {
        if (!done) {
            run();
        }
        if (cancelled) {
            throw new java.util.concurrent.CancellationException();
        }
        if (failure != null) {
            throw new ExecutionException(failure);
        }
        return result;
    }

    @Override
    public V get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        return get();
    }
}
