package org.teavm.classlib.java.lang;

public class TThreadGroup implements TThread.UncaughtExceptionHandler {
    private final String name;

    public TThreadGroup(String name) {
        this.name = name == null ? "main" : name;
    }

    public TThreadGroup(TThreadGroup parent, String name) {
        this(name);
    }

    public String getName() {
        return name;
    }

    public int activeCount() {
        return 1;
    }

    public int activeGroupCount() {
        return 0;
    }

    public boolean isDaemon() {
        return false;
    }

    public void setDaemon(boolean daemon) {
    }

    public void destroy() {
    }

    @Override
    public void uncaughtException(TThread thread, Throwable throwable) {
        throwable.printStackTrace();
    }
}
