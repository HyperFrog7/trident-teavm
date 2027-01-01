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

    public static TReadableByteChannel newChannel(InputStream in) {
        return new TReadableByteChannel() {
            private boolean open = true;
            @Override public int read(TByteBuffer dst) throws IOException {
                if (!open) throw new TClosedChannelException();
                int remaining = dst.remaining();
                if (remaining == 0) return 0;
                byte[] bytes = new byte[Math.min(remaining, 8192)];
                int n = in.read(bytes, 0, bytes.length);
                if (n < 0) return -1;
                dst.put(bytes, 0, n);
                return n;
            }
            @Override public boolean isOpen() { return open; }
            @Override public void close() throws IOException { open = false; in.close(); }
        };
    }

    public static TWritableByteChannel newChannel(OutputStream out) {
        return new TWritableByteChannel() {
            private boolean open = true;
            @Override public int write(TByteBuffer src) throws IOException {
                if (!open) throw new TClosedChannelException();
                int remaining = src.remaining();
                if (remaining == 0) return 0;
                byte[] bytes = new byte[remaining];
                src.get(bytes);
                out.write(bytes);
                return remaining;
            }
            @Override public boolean isOpen() { return open; }
            @Override public void close() throws IOException { open = false; out.close(); }
        };
    }

    public static java.io.Writer newWriter(TWritableByteChannel ch, java.nio.charset.Charset charset) {
        return new java.io.OutputStreamWriter(newOutputStream(ch), charset);
    }

    public static java.io.Writer newWriter(TWritableByteChannel ch, String charsetName) throws java.io.UnsupportedEncodingException {
        return new java.io.OutputStreamWriter(newOutputStream(ch), charsetName);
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
