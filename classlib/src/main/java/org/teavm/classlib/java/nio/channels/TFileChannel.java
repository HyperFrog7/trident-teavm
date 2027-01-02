package org.teavm.classlib.java.nio.channels;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.teavm.classlib.java.nio.TByteBuffer;
import org.teavm.classlib.java.nio.TMappedByteBuffer;
import org.teavm.runtime.fs.VirtualFile;
import org.teavm.runtime.fs.VirtualFileAccessor;
import org.teavm.runtime.fs.VirtualFileSystem;
import org.teavm.runtime.fs.VirtualFileSystemProvider;

/** Virtual-filesystem backed FileChannel for the browser runtime. */
public class TFileChannel implements TSeekableByteChannel, TReadableByteChannel, TWritableByteChannel {
    public static final class MapMode {
        public static final MapMode READ_ONLY = new MapMode("READ_ONLY");
        public static final MapMode READ_WRITE = new MapMode("READ_WRITE");
        public static final MapMode PRIVATE = new MapMode("PRIVATE");
        private final String name;

        private MapMode(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static final Map<String, TFileLock> LOCKS = new HashMap<>();

    private final String path;
    private final VirtualFileAccessor accessor;
    private final boolean readable;
    private final boolean writable;
    private final boolean append;
    private boolean open = true;
    private long position;

    private TFileChannel(String path, VirtualFileAccessor accessor, boolean readable, boolean writable, boolean append) {
        this.path = path;
        this.accessor = accessor;
        this.readable = readable;
        this.writable = writable;
        this.append = append;
    }

    public TFileChannel() {
        this.path = "";
        this.accessor = null;
        this.readable = false;
        this.writable = false;
        this.append = false;
    }

    public static TFileChannel open(java.nio.file.Path path, java.nio.file.OpenOption... options) throws IOException {
        String absolute = path.toAbsolutePath().normalize().toString();
        java.util.Set<org.teavm.classlib.java.nio.file.TOpenOption> converted = new java.util.LinkedHashSet<>();
        for (java.nio.file.OpenOption option : options) {
            converted.add(mapOption(String.valueOf(option)));
        }
        return openPath(absolute, converted);
    }

    public static TFileChannel openPath(String absolute, Set<? extends org.teavm.classlib.java.nio.file.TOpenOption> options)
            throws IOException {
        boolean read = false;
        boolean write = false;
        boolean create = false;
        boolean createNew = false;
        boolean truncate = false;
        boolean append = false;
        if (options.isEmpty()) {
            read = true;
        }
        for (Object raw : options) {
            String name = String.valueOf(raw);
            if (name.equals("READ")) {
                read = true;
            } else if (name.equals("WRITE")) {
                write = true;
            } else if (name.equals("APPEND")) {
                write = true;
                append = true;
            } else if (name.equals("CREATE")) {
                write = true;
                create = true;
            } else if (name.equals("CREATE_NEW")) {
                write = true;
                create = true;
                createNew = true;
            } else if (name.equals("TRUNCATE_EXISTING")) {
                write = true;
                truncate = true;
            } else if (name.equals("DELETE_ON_CLOSE") || name.equals("SPARSE")) {
                // no filesystem state to change
            } else if (name.equals("SYNC") || name.equals("DSYNC")) {
                write = true;
            } else {
                throw new UnsupportedOperationException("Unsupported open option " + name);
            }
        }
        if (!read && !write) {
            read = true;
        }

        VirtualFile file = VirtualFileSystemProvider.getInstance().getFile(absolute);
        if (file == null || !file.exists()) {
            if (!create) {
                throw new java.nio.file.NoSuchFileException(absolute);
            }
            int slash = absolute.lastIndexOf('/');
            String parentPath = slash <= 0 ? "/" : absolute.substring(0, slash);
            VirtualFile parent = VirtualFileSystemProvider.getInstance().getFile(parentPath);
            if (parent == null || !parent.isDirectory()) {
                throw new java.nio.file.NoSuchFileException(parentPath);
            }
            String name = absolute.substring(slash + 1);
            if (!parent.createFile(name)) {
                throw new java.nio.file.FileAlreadyExistsException(absolute);
            }
            file = VirtualFileSystemProvider.getInstance().getFile(absolute);
        } else if (createNew) {
            throw new java.nio.file.FileAlreadyExistsException(absolute);
        }
        if (file == null || !file.isFile()) {
            throw new java.io.IOException("Not a regular file: " + absolute);
        }
        if (!read && !writableAllowed(file)) {
            throw new java.nio.file.AccessDeniedException(absolute);
        }
        // The in-memory accessor truncates when opened writable without append, so
        // preserve the bytes here and truncate explicitly when asked.
        VirtualFileAccessor accessor = file.createAccessor(read, write, true);
        if (accessor == null) {
            throw new java.nio.file.AccessDeniedException(absolute);
        }
        TFileChannel channel = new TFileChannel(absolute, accessor, read, write, append);
        if (truncate) {
            accessor.resize(0);
        }
        if (append) {
            channel.position = accessor.size();
            accessor.seek((int) channel.position);
        } else {
            accessor.seek(0);
            channel.position = 0;
        }
        return channel;
    }

    private static boolean writableAllowed(VirtualFile file) {
        return file.canWrite();
    }

    private static org.teavm.classlib.java.nio.file.TOpenOption mapOption(String name) {
        if (name.equals("READ")) {
            return org.teavm.classlib.java.nio.file.TStandardOpenOption.READ;
        } else if (name.equals("WRITE")) {
            return org.teavm.classlib.java.nio.file.TStandardOpenOption.WRITE;
        } else if (name.equals("APPEND")) {
            return org.teavm.classlib.java.nio.file.TStandardOpenOption.APPEND;
        } else if (name.equals("TRUNCATE_EXISTING")) {
            return org.teavm.classlib.java.nio.file.TStandardOpenOption.TRUNCATE_EXISTING;
        } else if (name.equals("CREATE")) {
            return org.teavm.classlib.java.nio.file.TStandardOpenOption.CREATE;
        } else if (name.equals("CREATE_NEW")) {
            return org.teavm.classlib.java.nio.file.TStandardOpenOption.CREATE_NEW;
        } else if (name.equals("DELETE_ON_CLOSE")) {
            return org.teavm.classlib.java.nio.file.TStandardOpenOption.DELETE_ON_CLOSE;
        } else if (name.equals("SPARSE")) {
            return org.teavm.classlib.java.nio.file.TStandardOpenOption.SPARSE;
        } else if (name.equals("SYNC")) {
            return org.teavm.classlib.java.nio.file.TStandardOpenOption.SYNC;
        } else if (name.equals("DSYNC")) {
            return org.teavm.classlib.java.nio.file.TStandardOpenOption.DSYNC;
        }
        throw new UnsupportedOperationException("Unsupported open option " + name);
    }

    private void ensureOpen() throws IOException {
        if (!open) {
            throw new IOException("Channel is closed");
        }
    }

    private void ensureReadable() throws IOException {
        ensureOpen();
        if (!readable) {
            throw new IOException("Channel is not open for reading");
        }
    }

    private void ensureWritable() throws IOException {
        ensureOpen();
        if (!writable) {
            throw new IOException("Channel is not open for writing");
        }
    }

    public TFileLock tryLock() throws IOException {
        return tryLock(0L, Long.MAX_VALUE, false);
    }

    public TFileLock tryLock(long position, long size, boolean shared) throws IOException {
        ensureOpen();
        TFileLock existing = LOCKS.get(path);
        if (existing != null && existing.isValid() && existing.overlaps(position, size)) {
            return null;
        }
        TFileLock lock = new TFileLock(this, position, size);
        LOCKS.put(path, lock);
        return lock;
    }

    void releaseLock(TFileLock lock) {
        if (LOCKS.get(path) == lock) {
            LOCKS.remove(path);
        }
    }

    public TFileLock lock() throws IOException {
        TFileLock lock = tryLock();
        if (lock == null) {
            throw new IOException("File is already locked: " + path);
        }
        return lock;
    }

    public TFileLock lock(long position, long size, boolean shared) throws IOException {
        TFileLock lock = tryLock(position, size, shared);
        if (lock == null) {
            throw new IOException("File lock overlaps an existing lock: " + path);
        }
        return lock;
    }

    @Override
    public long size() throws IOException {
        ensureOpen();
        return accessor == null ? 0L : accessor.size();
    }

    @Override
    public long position() {
        return position;
    }

    @Override
    public TFileChannel position(long newPosition) throws IOException {
        ensureOpen();
        if (newPosition < 0) {
            throw new IllegalArgumentException("Negative position");
        }
        position = newPosition;
        accessor.seek((int) Math.min(Integer.MAX_VALUE, newPosition));
        return this;
    }

    private int readInto(byte[] buffer, int offset, int length, long at) throws IOException {
        if (length == 0) {
            return 0;
        }
        long size = accessor.size();
        if (at >= size) {
            return -1;
        }
        int available = (int) Math.min(length, size - at);
        accessor.seek((int) at);
        int read = accessor.read(buffer, offset, available);
        return read > 0 ? read : -1;
    }

    private int writeFrom(byte[] buffer, int offset, int length, long at) throws IOException {
        if (length == 0) {
            return 0;
        }
        accessor.seek((int) at);
        accessor.write(buffer, offset, length);
        return length;
    }

    public int read(TByteBuffer dst, long at) throws IOException {
        ensureReadable();
        if (at < 0) {
            throw new IllegalArgumentException("Negative position");
        }
        int total = 0;
        int remaining = dst.remaining();
        if (remaining == 0) {
            return 0;
        }
        byte[] chunk = new byte[Math.min(remaining, 65536)];
        long cursor = at;
        while (total < remaining) {
            int want = Math.min(chunk.length, remaining - total);
            int read = readInto(chunk, 0, want, cursor);
            if (read < 0) {
                break;
            }
            dst.put(chunk, 0, read);
            total += read;
            cursor += read;
            if (read < want) {
                break;
            }
        }
        return total == 0 ? -1 : total;
    }

    public int write(TByteBuffer src, long at) throws IOException {
        ensureWritable();
        if (at < 0) {
            throw new IllegalArgumentException("Negative position");
        }
        int remaining = src.remaining();
        int total = 0;
        byte[] chunk = new byte[Math.min(Math.max(1, remaining), 65536)];
        long cursor = at;
        while (src.hasRemaining()) {
            int want = Math.min(chunk.length, src.remaining());
            src.get(chunk, 0, want);
            total += writeFrom(chunk, 0, want, cursor);
            cursor += want;
        }
        return total;
    }

    @Override
    public int read(TByteBuffer dst) throws IOException {
        ensureReadable();
        int remaining = dst.remaining();
        if (remaining == 0) {
            return 0;
        }
        int total = 0;
        byte[] chunk = new byte[Math.min(remaining, 65536)];
        while (total < remaining) {
            int want = Math.min(chunk.length, remaining - total);
            int read = readInto(chunk, 0, want, position);
            if (read < 0) {
                break;
            }
            dst.put(chunk, 0, read);
            position += read;
            total += read;
            if (read < want) {
                break;
            }
        }
        return total == 0 ? -1 : total;
    }

    @Override
    public int write(TByteBuffer src) throws IOException {
        ensureWritable();
        if (!src.hasRemaining()) {
            return 0;
        }
        long at = append ? accessor.size() : position;
        int total = 0;
        byte[] chunk = new byte[Math.min(src.remaining(), 65536)];
        while (src.hasRemaining()) {
            int want = Math.min(chunk.length, src.remaining());
            src.get(chunk, 0, want);
            total += writeFrom(chunk, 0, want, at + total);
        }
        position = at + total;
        return total;
    }

    public TFileChannel truncate(long newSize) throws IOException {
        ensureWritable();
        if (newSize < 0) {
            throw new IllegalArgumentException("Negative size");
        }
        if (newSize < accessor.size()) {
            accessor.resize((int) newSize);
        }
        if (position > newSize) {
            position = newSize;
        }
        return this;
    }

    public void force(boolean metaData) throws IOException {
        ensureOpen();
        if (accessor != null) {
            accessor.flush();
        }
    }

    public TMappedByteBuffer map(MapMode mode, long position, long size) throws IOException {
        throw new IOException("Mapped files are not supported in the browser runtime");
    }

    public long read(TByteBuffer[] dsts, int offset, int length) throws IOException {
        long total = 0;
        for (int i = offset; i < offset + length; i++) {
            int read = read(dsts[i]);
            if (read < 0) {
                return total == 0 ? -1 : total;
            }
            total += read;
            if (dsts[i].hasRemaining()) {
                break;
            }
        }
        return total;
    }

    public long write(TByteBuffer[] srcs, int offset, int length) throws IOException {
        long total = 0;
        for (int i = offset; i < offset + length; i++) {
            total += write(srcs[i]);
        }
        return total;
    }

    public long transferTo(long start, long count, org.teavm.classlib.java.nio.channels.TWritableByteChannel target) throws IOException {
        ensureReadable();
        if (start < 0 || count < 0) {
            throw new IllegalArgumentException();
        }
        long size = accessor.size();
        if (start >= size || count == 0) {
            return 0;
        }
        long remaining = Math.min(count, size - start);
        byte[] buffer = new byte[Math.min(65536, (int) Math.min(Integer.MAX_VALUE, remaining))];
        long total = 0;
        while (remaining > 0) {
            int want = (int) Math.min(buffer.length, remaining);
            int read = readInto(buffer, 0, want, start + total);
            if (read <= 0) {
                break;
            }
            TByteBuffer wrap = TByteBuffer.wrap(buffer, 0, read);
            int written = target.write(wrap);
            total += written;
            if (written < read) {
                break;
            }
            remaining -= read;
        }
        return total;
    }

    public long transferFrom(org.teavm.classlib.java.nio.channels.TReadableByteChannel source, long start, long count) throws IOException {
        ensureWritable();
        if (start < 0 || count < 0) {
            throw new IllegalArgumentException();
        }
        byte[] buffer = new byte[65536];
        TByteBuffer wrap = TByteBuffer.wrap(buffer);
        long total = 0;
        while (total < count) {
            wrap.clear();
            wrap.limit((int) Math.min(buffer.length, count - total));
            int read = source.read(wrap);
            if (read <= 0) {
                break;
            }
            total += writeFrom(buffer, 0, read, start + total);
        }
        return total;
    }

    @Override
    public boolean isOpen() {
        return open;
    }

    @Override
    public void close() throws IOException {
        if (!open) {
            return;
        }
        open = false;
        if (accessor != null) {
            accessor.close();
        }
    }
}
