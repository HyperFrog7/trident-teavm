package org.teavm.classlib.java.nio.channels;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import org.teavm.classlib.java.nio.TByteBuffer;
import org.teavm.classlib.java.nio.TCharBuffer;

public final class TChannels {
    private TChannels() {
    }

    public static InputStream newInputStream(TReadableByteChannel ch) {
        return new InputStream() {
            @Override public int read() throws IOException {
                TByteBuffer b = TByteBuffer.allocate(1);
                int n = ch.read(b);
                if (n <= 0) return -1;
                b.flip();
                return b.get() & 0xff;
            }
        };
    }

    public static OutputStream newOutputStream(TWritableByteChannel ch) {
        return new OutputStream() {
            @Override public void write(int b) throws IOException {
                TByteBuffer buf = TByteBuffer.allocate(1);
                buf.put((byte) b);
                buf.flip();
                ch.write(buf);
            }
        };
    }
}
