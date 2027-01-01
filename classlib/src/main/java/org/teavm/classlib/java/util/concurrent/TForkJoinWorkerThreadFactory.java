package org.teavm.classlib.java.util.concurrent;

public interface TForkJoinWorkerThreadFactory {
    TForkJoinWorkerThread newThread(TForkJoinPool pool);
}
