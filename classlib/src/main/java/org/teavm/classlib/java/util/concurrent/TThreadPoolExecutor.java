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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import org.teavm.classlib.java.lang.TRunnable;

public class TThreadPoolExecutor extends TAbstractExecutorService {
    private final int corePoolSize;
    private final int maximumPoolSize;
    private long keepAliveTime;
    private final TBlockingQueue<TRunnable> workQueue;
    private ThreadFactory threadFactory;
    private RejectedExecutionHandler handler;
    private boolean shutdown;
    private int completedTasks;

    public TThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit,
            TBlockingQueue<TRunnable> workQueue) {
        this(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, null, null);
    }

    public TThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit,
            TBlockingQueue<TRunnable> workQueue, ThreadFactory threadFactory) {
        this(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory, null);
    }

    public TThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit,
            TBlockingQueue<TRunnable> workQueue, RejectedExecutionHandler handler) {
        this(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, null, handler);
    }

    public TThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit,
            TBlockingQueue<TRunnable> workQueue, ThreadFactory threadFactory,
            RejectedExecutionHandler handler) {
        if (corePoolSize < 0 || maximumPoolSize <= 0 || maximumPoolSize < corePoolSize || keepAliveTime < 0) {
            throw new IllegalArgumentException();
        }
        this.corePoolSize = corePoolSize;
        this.maximumPoolSize = maximumPoolSize;
        this.keepAliveTime = unit.toNanos(keepAliveTime);
        this.workQueue = workQueue;
        this.threadFactory = threadFactory != null ? threadFactory : TExecutors.defaultThreadFactory();
        this.handler = handler != null ? handler : new RejectedExecutionHandler() {
            @Override
            public void rejectedExecution(Runnable r, java.util.concurrent.ThreadPoolExecutor executor) {
                throw new RejectedExecutionException();
            }
        };
    }

    @Override
    public void execute(TRunnable command) {
        if (command == null) {
            throw new NullPointerException();
        }
        if (shutdown) {
            handler.rejectedExecution(new Runnable() {
                @Override
                public void run() {
                    command.run();
                }
            }, null);
            return;
        }
        workQueue.offer(command);
    }

    @Override
    public void shutdown() {
        shutdown = true;
    }

    @Override
    public List<TRunnable> shutdownNow() {
        shutdown = true;
        List<TRunnable> remaining = new ArrayList<>();
        TRunnable task;
        while ((task = workQueue.poll()) != null) {
            remaining.add(task);
        }
        return remaining;
    }

    @Override
    public boolean isShutdown() {
        return shutdown;
    }

    @Override
    public boolean isTerminated() {
        return shutdown && workQueue.isEmpty();
    }

    @Override
    public boolean awaitTermination(long timeout, TimeUnit unit) {
        return isTerminated();
    }

    public int getCorePoolSize() {
        return corePoolSize;
    }

    public int getMaximumPoolSize() {
        return maximumPoolSize;
    }

    public long getKeepAliveTime(TimeUnit unit) {
        return unit.convert(keepAliveTime, TimeUnit.NANOSECONDS);
    }

    public void setKeepAliveTime(long time, TimeUnit unit) {
        keepAliveTime = unit.toNanos(time);
    }

    public TBlockingQueue<TRunnable> getQueue() {
        return workQueue;
    }

    public int getPoolSize() {
        return 0;
    }

    public int getActiveCount() {
        return 0;
    }

    public int getLargestPoolSize() {
        return 0;
    }

    public long getTaskCount() {
        return completedTasks + workQueue.size();
    }

    public long getCompletedTaskCount() {
        return completedTasks;
    }

    public int getQueueSize() {
        return workQueue.size();
    }

    public boolean remove(TRunnable task) {
        return workQueue.remove(task);
    }

    public void purge() {
    }

    public void setCorePoolSize(int corePoolSize) {
        if (corePoolSize < 0) {
            throw new IllegalArgumentException();
        }
    }

    public void setMaximumPoolSize(int maximumPoolSize) {
        if (maximumPoolSize <= 0) {
            throw new IllegalArgumentException();
        }
    }

    public boolean allowsCoreThreadTimeOut() {
        return false;
    }

    public void allowCoreThreadTimeOut(boolean value) {
    }

    public boolean prestartCoreThread() {
        return false;
    }

    public int prestartAllCoreThreads() {
        return 0;
    }

    public ThreadFactory getThreadFactory() {
        return threadFactory;
    }

    public void setThreadFactory(ThreadFactory threadFactory) {
        this.threadFactory = threadFactory;
    }

    public RejectedExecutionHandler getRejectedExecutionHandler() {
        return handler;
    }

    public void setRejectedExecutionHandler(RejectedExecutionHandler handler) {
        this.handler = handler;
    }

    protected void beforeExecute(Thread t, Runnable r) {
    }

    protected void afterExecute(Runnable r, Throwable t) {
    }

    protected void terminated() {
    }
}
