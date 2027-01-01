package org.teavm.classlib.java.util.concurrent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.teavm.classlib.java.lang.TRunnable;

public abstract class TAbstractExecutorService implements TExecutorService {
    @Override
    public <T> TFuture<T> submit(Callable<T> task) {
        TFutureTask<T> future = new TFutureTask<>(task);
        execute(future);
        return future;
    }

    @Override
    public <T> TFuture<T> submit(TRunnable task, T result) {
        TFutureTask<T> future = new TFutureTask<>(task, result);
        execute(future);
        return future;
    }

    @Override
    public TFuture<?> submit(TRunnable task) {
        return submit(task, null);
    }

    @Override
    public <T> List<TFuture<T>> invokeAll(Collection<? extends Callable<T>> tasks) {
        List<TFuture<T>> futures = new ArrayList<>();
        for (Callable<T> task : tasks) {
            futures.add(submit(task));
        }
        return futures;
    }

    @Override
    public <T> List<TFuture<T>> invokeAll(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) {
        return invokeAll(tasks);
    }

    @Override
    public <T> T invokeAny(Collection<? extends Callable<T>> tasks) throws InterruptedException, ExecutionException {
        ExecutionException last = null;
        for (Callable<T> task : tasks) {
            try {
                return task.call();
            } catch (Exception e) {
                last = new ExecutionException(e);
            }
        }
        throw last != null ? last : new ExecutionException("No tasks", null);
    }

    @Override
    public <T> T invokeAny(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit)
            throws InterruptedException, ExecutionException, TimeoutException {
        return invokeAny(tasks);
    }
}
