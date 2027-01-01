/*
 *  Copyright 2026 Trident contributors.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.teavm.classlib.java.util.concurrent;

import java.util.concurrent.Callable;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import org.teavm.classlib.java.lang.TRunnable;

/**
 * Browser-side scheduled executor. Delays are not queued yet: tasks run on the
 * calling turn and return an already completed future.
 */
public class TScheduledThreadPoolExecutor extends TThreadPoolExecutor implements TScheduledExecutorService {
    private boolean removeOnCancel;
    private boolean executeExistingDelayedTasksAfterShutdown = true;
    private boolean continueExistingPeriodicTasksAfterShutdown;

    public TScheduledThreadPoolExecutor(int corePoolSize) {
        super(corePoolSize, Integer.MAX_VALUE, 0L, TimeUnit.NANOSECONDS, new TLinkedBlockingQueue<TRunnable>());
    }

    public TScheduledThreadPoolExecutor(int corePoolSize, ThreadFactory threadFactory) {
        this(corePoolSize);
        setThreadFactory(threadFactory);
    }

    public TScheduledThreadPoolExecutor(int corePoolSize, RejectedExecutionHandler handler) {
        this(corePoolSize);
        setRejectedExecutionHandler(handler);
    }

    public TScheduledThreadPoolExecutor(int corePoolSize, ThreadFactory threadFactory,
            RejectedExecutionHandler handler) {
        this(corePoolSize);
        setThreadFactory(threadFactory);
        setRejectedExecutionHandler(handler);
    }

    @Override
    public <V> TScheduledFuture<V> schedule(Callable<V> callable, long delay, TimeUnit unit) {
        TFutureTask<V> task = new TFutureTask<>(callable);
        task.run();
        return new CompletedScheduledFuture<>(task);
    }

    @Override
    public TScheduledFuture<?> schedule(TRunnable command, long delay, TimeUnit unit) {
        TFutureTask<Object> task = new TFutureTask<>(command, null);
        task.run();
        return new CompletedScheduledFuture<>(task);
    }

    @Override
    public TScheduledFuture<?> scheduleAtFixedRate(TRunnable command, long initialDelay, long period,
            TimeUnit unit) {
        return schedule(command, initialDelay, unit);
    }

    @Override
    public TScheduledFuture<?> scheduleWithFixedDelay(TRunnable command, long initialDelay, long delay,
            TimeUnit unit) {
        return schedule(command, initialDelay, unit);
    }

    public void setRemoveOnCancelPolicy(boolean value) {
        removeOnCancel = value;
    }

    public boolean getRemoveOnCancelPolicy() {
        return removeOnCancel;
    }

    public void setExecuteExistingDelayedTasksAfterShutdownPolicy(boolean value) {
        executeExistingDelayedTasksAfterShutdown = value;
    }

    public boolean getExecuteExistingDelayedTasksAfterShutdownPolicy() {
        return executeExistingDelayedTasksAfterShutdown;
    }

    public void setContinueExistingPeriodicTasksAfterShutdownPolicy(boolean value) {
        continueExistingPeriodicTasksAfterShutdown = value;
    }

    public boolean getContinueExistingPeriodicTasksAfterShutdownPolicy() {
        return continueExistingPeriodicTasksAfterShutdown;
    }

    public void shutdown() {
        super.shutdown();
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
}
