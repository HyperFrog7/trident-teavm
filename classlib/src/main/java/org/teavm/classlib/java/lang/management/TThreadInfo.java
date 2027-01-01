package org.teavm.classlib.java.lang.management;

public class TThreadInfo {
    private final long threadId;
    private final String threadName;
    private final String info;

    public TThreadInfo(long threadId, String threadName, String info) {
        this.threadId = threadId;
        this.threadName = threadName;
        this.info = info;
    }

    public long getThreadId() { return threadId; }
    public String getThreadName() { return threadName; }
    public Thread.State getThreadState() { return Thread.State.RUNNABLE; }
    public boolean isDaemon() { return false; }
    public StackTraceElement[] getStackTrace() { return new StackTraceElement[0]; }
    public String toString() { return info; }
}
