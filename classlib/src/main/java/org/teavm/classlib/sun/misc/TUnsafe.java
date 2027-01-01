package org.teavm.classlib.sun.misc;

public class TUnsafe {

    public static TUnsafe getUnsafe() { return new TUnsafe(); }

    public int arrayBaseOffset(Class<?> type) { return 0; }
    public int arrayIndexScale(Class<?> type) { return 1; }
    public int addressSize() { return 8; }
    public int pageSize() { return 4096; }
    public long objectFieldOffset(java.lang.reflect.Field field) { return 0L; }
    public long objectFieldOffset(Class<?> type, String name) { return 0L; }
    public Object allocateInstance(Class<?> type) throws InstantiationException {
        throw new InstantiationException("Unsafe allocation is not available");
    }
    public void ensureClassInitialized(Class<?> type) { }
    public long allocateMemory(long bytes) { return 0L; }
    public long reallocateMemory(long address, long bytes) { return 0L; }
    public void freeMemory(long address) { }
    public void setMemory(Object base, long offset, long bytes, byte value) { }
    public void setMemory(long address, long bytes, byte value) { }
    public void copyMemory(Object srcBase, long srcOffset, Object destBase, long destOffset, long bytes) { }
    public void copyMemory(long srcAddress, long destAddress, long bytes) { }
    public long getAddress(long address) { return 0L; }
    public void putAddress(long address, long value) { }
    public long getAddress(Object base, long offset) { return 0L; }
    public void putAddress(Object base, long offset, long value) { }
    public byte getByte(Object base, long offset) { return 0; }
    public void putByte(Object base, long offset, byte value) { }
    public byte getByte(long address) { return 0; }
    public void putByte(long address, byte value) { }
    public short getShort(Object base, long offset) { return 0; }
    public void putShort(Object base, long offset, short value) { }
    public short getShort(long address) { return 0; }
    public void putShort(long address, short value) { }
    public char getChar(Object base, long offset) { return 0; }
    public void putChar(Object base, long offset, char value) { }
    public char getChar(long address) { return 0; }
    public void putChar(long address, char value) { }
    public int getInt(Object base, long offset) { return 0; }
    public void putInt(Object base, long offset, int value) { }
    public int getInt(long address) { return 0; }
    public void putInt(long address, int value) { }
    public long getLong(Object base, long offset) { return 0L; }
    public void putLong(Object base, long offset, long value) { }
    public long getLong(long address) { return 0L; }
    public void putLong(long address, long value) { }
    public float getFloat(Object base, long offset) { return 0F; }
    public void putFloat(Object base, long offset, float value) { }
    public float getFloat(long address) { return 0F; }
    public void putFloat(long address, float value) { }
    public double getDouble(Object base, long offset) { return 0D; }
    public void putDouble(Object base, long offset, double value) { }
    public double getDouble(long address) { return 0D; }
    public void putDouble(long address, double value) { }
    public boolean getBoolean(Object base, long offset) { return false; }
    public void putBoolean(Object base, long offset, boolean value) { }
    public Object getObject(Object base, long offset) { return null; }
    public void putObject(Object base, long offset, Object value) { }
    public Object getObjectVolatile(Object base, long offset) { return null; }
    public void putObjectVolatile(Object base, long offset, Object value) { }
    public int getIntVolatile(Object base, long offset) { return 0; }
    public void putIntVolatile(Object base, long offset, int value) { }
    public long getLongVolatile(Object base, long offset) { return 0L; }
    public void putLongVolatile(Object base, long offset, long value) { }
    public float getFloatVolatile(Object base, long offset) { return 0F; }
    public void putFloatVolatile(Object base, long offset, float value) { }
    public double getDoubleVolatile(Object base, long offset) { return 0D; }
    public void putDoubleVolatile(Object base, long offset, double value) { }
    public boolean compareAndSwapObject(Object base, long offset, Object expected, Object value) { return false; }
    public boolean compareAndSwapInt(Object base, long offset, int expected, int value) { return false; }
    public boolean compareAndSwapLong(Object base, long offset, long expected, long value) { return false; }
    public Object compareAndExchangeObject(Object base, long offset, Object expected, Object value) { return expected; }
    public int compareAndExchangeInt(Object base, long offset, int expected, int value) { return expected; }
    public long compareAndExchangeLong(Object base, long offset, long expected, long value) { return expected; }
    public int getAndAddInt(Object base, long offset, int delta) { return 0; }
    public long getAndAddLong(Object base, long offset, long delta) { return 0L; }
    public int getAndSetInt(Object base, long offset, int value) { return 0; }
    public long getAndSetLong(Object base, long offset, long value) { return 0L; }
    public Object getAndSetObject(Object base, long offset, Object value) { return null; }
    public void putOrderedObject(Object base, long offset, Object value) { }
    public void putOrderedInt(Object base, long offset, int value) { }
    public void putOrderedLong(Object base, long offset, long value) { }
    public void putOrderedBoolean(Object base, long offset, boolean value) { }
    public void putOrderedByte(Object base, long offset, byte value) { }
    public void putOrderedShort(Object base, long offset, short value) { }
    public void putOrderedChar(Object base, long offset, char value) { }
    public void putOrderedFloat(Object base, long offset, float value) { }
    public void putOrderedDouble(Object base, long offset, double value) { }
    public boolean compareAndSetObject(Object base, long offset, Object expected, Object value) { return compareAndSwapObject(base, offset, expected, value); }
    public boolean compareAndSetInt(Object base, long offset, int expected, int value) { return compareAndSwapInt(base, offset, expected, value); }
    public boolean compareAndSetLong(Object base, long offset, long expected, long value) { return compareAndSwapLong(base, offset, expected, value); }
    public boolean weakCompareAndSetObject(Object base, long offset, Object expected, Object value) { return compareAndSwapObject(base, offset, expected, value); }
    public boolean weakCompareAndSetInt(Object base, long offset, int expected, int value) { return compareAndSwapInt(base, offset, expected, value); }
    public boolean weakCompareAndSetLong(Object base, long offset, long expected, long value) { return compareAndSwapLong(base, offset, expected, value); }
    public void loadFence() { }
    public void storeFence() { }
    public void fullFence() { }
    public void throwException(Throwable ex) { }
}
