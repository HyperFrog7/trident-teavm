package org.teavm.classlib.java.util.concurrent.locks;

import java.io.Serializable;
import java.util.concurrent.TimeUnit;

/** Single-threaded browser implementation of a reentrant mutex. */
public class TReentrantLock implements TLock, Serializable {
    private Thread owner;
    private int holds;

    public TReentrantLock() {
    }

    public TReentrantLock(boolean fair) {
    }

    @Override
    public void lock() {
        Thread current = Thread.currentThread();
        if (owner == current) {
            holds++;
            return;
        }
        owner = current;
        holds = 1;
    }

    @Override
    public void lockInterruptibly() {
        lock();
    }

    @Override
    public boolean tryLock() {
        lock();
        return true;
    }

    @Override
    public boolean tryLock(long time, TimeUnit unit) {
        lock();
        return true;
    }

    @Override
    public void unlock() {
        if (owner != Thread.currentThread() || holds == 0) {
            throw new IllegalMonitorStateException();
        }
        if (--holds == 0) {
            owner = null;
        }
    }

    public int getHoldCount() {
        return owner == Thread.currentThread() ? holds : 0;
    }

    public boolean isHeldByCurrentThread() {
        return owner == Thread.currentThread() && holds > 0;
    }

    public boolean isLocked() {
        return holds > 0;
    }

    public boolean isFair() {
        return false;
    }

    public boolean hasQueuedThreads() {
        return false;
    }

    public boolean hasQueuedThread(Thread thread) {
        return false;
    }

    public int getQueueLength() {
        return 0;
    }

    @Override
    public TCondition newCondition() {
        throw new UnsupportedOperationException("Conditions are unavailable in the browser runtime");
    }

    protected Thread getOwner() {
        return owner;
    }
}
