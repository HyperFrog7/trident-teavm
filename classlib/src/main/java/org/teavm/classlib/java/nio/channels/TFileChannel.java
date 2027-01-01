package org.teavm.classlib.java.nio.channels;

import java.io.IOException;
import org.teavm.classlib.java.nio.TMappedByteBuffer;
import org.teavm.classlib.java.nio.TByteBuffer;

/** Minimal browser FileChannel surface; mapped data files are unavailable. */
public class TFileChannel implements TSeekableByteChannel, TReadableByteChannel, TWritableByteChannel {
    public static final class MapMode {
        public static final MapMode READ_ONLY = new MapMode("READ_ONLY");
        public static final MapMode READ_WRITE = new MapMode("READ_WRITE");
        public static final MapMode PRIVATE = new MapMode("PRIVATE");
        private final String name;
        private MapMode(String name) { this.name = name; }
        @Override public String toString() { return name; }
    }

    private boolean open = true;
    private long position;

    public TFileChannel() {
    }

    public static TFileChannel open(java.nio.file.Path path, java.nio.file.OpenOption... options) throws IOException {
        return new TFileChannel();
    }

    public TFileLock tryLock() throws IOException {
        return new TFileLock(this, 0L, Long.MAX_VALUE);
    }

    @Override
    public long size() throws IOException {
        return 0L;
    }

    public long position() {
        return position;
    }

    public TFileChannel position(long newPosition) throws IOException {
        position = newPosition;
        return this;
    }

    public int read(TByteBuffer dst, long position) throws IOException {
        return -1;
    }

    public int write(TByteBuffer src, long position) throws IOException {
        int remaining = src.remaining();
        src.position(src.limit());
        return remaining;
    }

    public TMappedByteBuffer map(MapMode mode, long position, long size) throws IOException {
        throw new IOException("Mapped files are not supported in the browser runtime");
    }

    @Override
    public int read(TByteBuffer dst) throws IOException {
        return -1;
    }

    @Override
    public int write(TByteBuffer src) throws IOException {
        int remaining = src.remaining();
        src.position(src.limit());
        return remaining;
    }

    public long read(TByteBuffer[] dsts, int offset, int length) throws IOException {
        return 0L;
    }

    public long write(TByteBuffer[] srcs, int offset, int length) throws IOException {
        long total = 0;
        for (int i = offset; i < offset + length; i++) total += write(srcs[i]);
        return total;
    }

    public long transferTo(long position, long count, java.nio.channels.WritableByteChannel target)
            throws IOException {
        return 0L;
    }

    public long transferFrom(java.nio.channels.ReadableByteChannel src, long position, long count)
            throws IOException {
        return 0L;
    }

    @Override
    public TFileChannel truncate(long size) throws IOException {
        return this;
    }

    public void force(boolean metaData) throws IOException {
    }

    @Override
    public boolean isOpen() {
        return open;
    }

    @Override
    public void close() throws IOException {
        open = false;
    }
}
