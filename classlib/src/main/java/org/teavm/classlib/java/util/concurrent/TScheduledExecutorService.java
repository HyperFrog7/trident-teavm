package org.teavm.classlib.java.util.concurrent;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import org.teavm.classlib.java.lang.TRunnable;

public interface TScheduledExecutorService extends TExecutorService {
    <V> TScheduledFuture<V> schedule(Callable<V> callable, long delay, TimeUnit unit);
    TScheduledFuture<?> schedule(TRunnable command, long delay, TimeUnit unit);
    TScheduledFuture<?> scheduleAtFixedRate(TRunnable command, long initialDelay, long period, TimeUnit unit);
    TScheduledFuture<?> scheduleWithFixedDelay(TRunnable command, long initialDelay, long delay, TimeUnit unit);
}
