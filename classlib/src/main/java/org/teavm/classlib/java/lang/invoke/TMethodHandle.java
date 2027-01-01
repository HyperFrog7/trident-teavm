package org.teavm.classlib.java.lang.invoke;

import java.io.Serializable;
import java.nio.Buffer;
import java.nio.ByteBuffer;

/** Minimal MethodHandle surface for browser linkage; invoke stubs return defaults. */
public class TMethodHandle {
    protected TMethodHandle() {
    }

    public final TMethodHandle bindTo(Object x) {
        return this;
    }

    public final TMethodType type() {
        return TMethodType.methodType(void.class);
    }

    public TMethodHandle asType(TMethodType newType) {
        return this;
    }

    public TMethodHandle asFixedArity() {
        return this;
    }

    public TMethodHandle asVarargsCollector(Class<?> arrayType) {
        return this;
    }

    public boolean isVarargsCollector() {
        return false;
    }

    public Object invokeWithArguments(Object... arguments) throws Throwable {
        return null;
    }

    public Object invokeWithArguments(java.util.List<?> arguments) throws Throwable {
        return null;
    }

    public void invoke(long a) throws Throwable {
    }

    public long invokeExact(long a) throws Throwable {
        return 0L;
    }

    public ByteBuffer invokeExact(long a, long b) throws Throwable {
        return null;
    }

    public void invokeExact() throws Throwable {
    }

    public ByteBuffer invokeExact(long a, int b) throws Throwable {
        return null;
    }

    public void invokeExact(ByteBuffer buffer) throws Throwable {
    }

    public ByteBuffer invokeExact(ByteBuffer buffer, int index) throws Throwable {
        return buffer;
    }

    public ByteBuffer invokeExact(ByteBuffer buffer, int index, int value) throws Throwable {
        return buffer;
    }

    public ByteBuffer invokeExact(ByteBuffer buffer, int index, ByteBuffer source, int sourceIndex, int length)
            throws Throwable {
        return buffer;
    }

    public ByteBuffer invokeExact(ByteBuffer buffer, int index, byte[] source, int sourceIndex, int length)
            throws Throwable {
        return buffer;
    }

    public long invokeExact(Buffer buffer) throws Throwable {
        return 0L;
    }

    public Object invokeExact(Class<?> type, int length) throws Throwable {
        return null;
    }
}
