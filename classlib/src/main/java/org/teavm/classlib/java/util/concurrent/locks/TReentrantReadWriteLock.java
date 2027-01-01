package org.teavm.classlib.java.util.concurrent.locks;

import java.io.Serializable;
import java.util.concurrent.TimeUnit;

/** Single-threaded browser implementation; writes and reads share one reentrant mutex. */
public class TReentrantReadWriteLock implements TReadWriteLock, Serializable {
    public static class ReadLock extends TReentrantLock {
        ReadLock() {
        }

        @Override
        public String toString() {
            return "ReadLock";
        }
    }

    public static class WriteLock extends TReentrantLock {
        WriteLock() {
        }

        @Override
        public String toString() {
            return "WriteLock";
        }
    }

    private final ReadLock readLock = new ReadLock();
    private final WriteLock writeLock = new WriteLock();

    public TReentrantReadWriteLock() {
    }

    public TReentrantReadWriteLock(boolean fair) {
    }

    public ReadLock readLock() {
        return readLock;
    }

    public WriteLock writeLock() {
        return writeLock;
    }

    public boolean isFair() {
        return false;
    }

    public boolean isWriteLocked() {
        return readLock.isLocked();
    }

    public boolean isWriteLockedByCurrentThread() {
        return readLock.isHeldByCurrentThread();
    }

    public int getWriteHoldCount() {
        return readLock.getHoldCount();
    }

    public int getReadLockCount() {
        return readLock.isHeldByCurrentThread() ? readLock.getHoldCount() : 0;
    }

    public int getReadHoldCount() {
        return getReadLockCount();
    }

    public boolean hasQueuedThreads() {
        return false;
    }

    public int getQueueLength() {
        return 0;
    }
}
