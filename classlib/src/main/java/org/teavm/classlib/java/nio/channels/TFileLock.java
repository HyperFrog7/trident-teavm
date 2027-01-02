package org.teavm.classlib.java.nio.channels;

/** In-process file lock backed by the virtual filesystem channel. */
public class TFileLock implements AutoCloseable {
    private final TFileChannel channel;
    private final long position;
    private final long size;
    private volatile boolean valid = true;

    protected TFileLock(TFileChannel channel, long position, long size) {
        this.channel = channel;
        this.position = position;
        this.size = size;
    }

    public TFileChannel channel() {
        return channel;
    }

    public long position() {
        return position;
    }

    public long size() {
        return size;
    }

    public boolean isValid() {
        return valid;
    }

    public boolean isShared() {
        return false;
    }

    public boolean overlaps(long position, long size) {
        return this.position < position + size && position < this.position + this.size;
    }

    @Override
    public void close() {
        release();
    }

    public void release() {
        if (!valid) {
            return;
        }
        valid = false;
        channel.releaseLock(this);
    }
}
