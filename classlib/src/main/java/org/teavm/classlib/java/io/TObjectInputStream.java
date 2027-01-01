package org.teavm.classlib.java.io;

public class TObjectInputStream extends TInputStream {
    public TObjectInputStream(TInputStream in) throws TIOException {
        if (in == null) {
            throw new NullPointerException();
        }
    }

    @Override public int read() { return -1; }
    @Override public int read(byte[] b) { return -1; }
    @Override public int read(byte[] b, int off, int len) { return -1; }
    @Override public void close() { }
    public Object readObject() throws ClassNotFoundException, TIOException {
        throw new TIOException("object serialization unavailable");
    }
    public void defaultReadObject() throws TIOException {
        throw new TIOException("object serialization unavailable");
    }
    public int readInt() throws TIOException { return 0; }
    public int readByte() throws TIOException { return 0; }
    public boolean readBoolean() throws TIOException { return false; }
    public String readUTF() throws TIOException { return ""; }
}
