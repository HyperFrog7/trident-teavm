package org.teavm.classlib.java.lang.invoke;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.teavm.classlib.java.lang.reflect.TField;

public final class TVarHandleSupport {
    private TVarHandleSupport() {
    }

    public static TVarHandle arrayElementHandle(Class<?> arrayClass) {
        if (arrayClass == null || !arrayClass.isArray()) {
            throw new IllegalArgumentException("not an array class");
        }
        TVarHandle handle = new TVarHandle();
        handle.kind = 1;
        return handle;
    }

    public static TVarHandle byteArrayViewHandle(Class<?> viewArrayClass, ByteOrder order) {
        TVarHandle handle = new TVarHandle();
        handle.kind = 2;
        handle.viewType = viewType(viewArrayClass);
        handle.bigEndian = order == ByteOrder.BIG_ENDIAN;
        return handle;
    }

    public static TVarHandle byteBufferViewHandle(Class<?> viewArrayClass, ByteOrder order) {
        TVarHandle handle = new TVarHandle();
        handle.kind = 3;
        handle.viewType = viewType(viewArrayClass);
        handle.bigEndian = order == ByteOrder.BIG_ENDIAN;
        return handle;
    }

    private static int viewType(Class<?> viewArrayClass) {
        Class<?> component = viewArrayClass != null ? viewArrayClass.getComponentType() : null;
        if (component == short.class) {
            return 0;
        } else if (component == int.class) {
            return 1;
        } else if (component == long.class) {
            return 2;
        } else if (component == char.class) {
            return 3;
        } else if (component == float.class) {
            return 4;
        } else if (component == double.class) {
            return 5;
        } else if (component == byte.class) {
            return 6;
        }
        throw new IllegalArgumentException("unsupported view type");
    }

    public static TVarHandle findFieldHandle(Class<?> recv, String name, Class<?> type) throws NoSuchFieldException {
        TField field = (TField) (Object) recv.getDeclaredField(name);
        if (type != null && (Object) field.getType() != (Object) type) {
            throw new NoSuchFieldException(name);
        }
        TVarHandle handle = new TVarHandle();
        handle.kind = 0;
        handle.field = field;
        return handle;
    }

    public static TVarHandle unreflectFieldHandle(java.lang.reflect.Field field) throws IllegalAccessException {
        if (field == null) {
            throw new NullPointerException();
        }
        TVarHandle handle = new TVarHandle();
        handle.kind = 0;
        handle.field = (TField) (Object) field;
        return handle;
    }

    public static Object get(TVarHandle handle, Object a, Object b) {
        return read(handle, a, b);
    }

    public static void set(TVarHandle handle, Object a, Object b, Object value) {
        write(handle, a, b, value);
    }

    public static boolean compareAndSet(TVarHandle handle, Object a, Object b, Object expected, Object update) {
        Object current = read(handle, a, b);
        boolean primitive;
        if (handle.kind == 0) {
            primitive = handle.field.getType().isPrimitive();
        } else if (handle.kind == 1) {
            primitive = !(a instanceof Object[]);
        } else {
            primitive = true;
        }
        boolean equal;
        if (primitive) {
            equal = current == expected || (current != null && current.equals(expected));
        } else {
            equal = current == expected;
        }
        if (!equal) {
            return false;
        }
        write(handle, a, b, update);
        return true;
    }

    public static Object getAndSet(TVarHandle handle, Object a, Object b, Object value) {
        Object old = read(handle, a, b);
        write(handle, a, b, value);
        return old;
    }

    public static Object getAndAdd(TVarHandle handle, Object a, Object b, Object delta) {
        Object old = read(handle, a, b);
        Object updated;
        if (old instanceof Integer) {
            updated = Integer.valueOf(((Integer) old).intValue() + ((Number) delta).intValue());
        } else if (old instanceof Long) {
            updated = Long.valueOf(((Long) old).longValue() + ((Number) delta).longValue());
        } else if (old instanceof Short) {
            updated = Short.valueOf((short) (((Short) old).shortValue() + ((Number) delta).intValue()));
        } else if (old instanceof Byte) {
            updated = Byte.valueOf((byte) (((Byte) old).byteValue() + ((Number) delta).intValue()));
        } else if (old instanceof Character) {
            updated = Character.valueOf((char) (((Character) old).charValue() + ((Number) delta).intValue()));
        } else {
            throw new IllegalArgumentException("not a numeric variable");
        }
        write(handle, a, b, updated);
        return old;
    }

    public static void fence() {
    }

    private static Object read(TVarHandle handle, Object a, Object b) {
        switch (handle.kind) {
            case 0:
                return handle.field.getWithoutCheck(a);
            case 1:
                return readArray(a, ((Number) b).intValue());
            case 2:
                return readByteView((byte[]) a, ((Number) b).intValue(), handle.viewType, handle.bigEndian);
            case 3:
                return readBufferView((ByteBuffer) a, ((Number) b).intValue(), handle.viewType,
                        handle.bigEndian);
            default:
                return null;
        }
    }

    private static void write(TVarHandle handle, Object a, Object b, Object value) {
        switch (handle.kind) {
            case 0:
                handle.field.setWithoutCheck(a, value);
                break;
            case 1:
                writeArray(a, ((Number) b).intValue(), value);
                break;
            case 2:
                writeByteView((byte[]) a, ((Number) b).intValue(), handle.viewType, handle.bigEndian, value);
                break;
            case 3:
                writeBufferView((ByteBuffer) a, ((Number) b).intValue(), handle.viewType, handle.bigEndian,
                        value);
                break;
            default:
                break;
        }
    }

    private static Object readArray(Object array, int index) {
        if (array instanceof Object[]) {
            return ((Object[]) array)[index];
        } else if (array instanceof int[]) {
            return Integer.valueOf(((int[]) array)[index]);
        } else if (array instanceof long[]) {
            return Long.valueOf(((long[]) array)[index]);
        } else if (array instanceof short[]) {
            return Short.valueOf(((short[]) array)[index]);
        } else if (array instanceof byte[]) {
            return Byte.valueOf(((byte[]) array)[index]);
        } else if (array instanceof char[]) {
            return Character.valueOf(((char[]) array)[index]);
        } else if (array instanceof boolean[]) {
            return Boolean.valueOf(((boolean[]) array)[index]);
        } else if (array instanceof float[]) {
            return Float.valueOf(((float[]) array)[index]);
        } else if (array instanceof double[]) {
            return Double.valueOf(((double[]) array)[index]);
        }
        throw new IllegalArgumentException("not an array");
    }

    private static void writeArray(Object array, int index, Object value) {
        if (array instanceof Object[]) {
            ((Object[]) array)[index] = value;
        } else if (array instanceof int[]) {
            ((int[]) array)[index] = ((Number) value).intValue();
        } else if (array instanceof long[]) {
            ((long[]) array)[index] = ((Number) value).longValue();
        } else if (array instanceof short[]) {
            ((short[]) array)[index] = ((Number) value).shortValue();
        } else if (array instanceof byte[]) {
            ((byte[]) array)[index] = ((Number) value).byteValue();
        } else if (array instanceof char[]) {
            ((char[]) array)[index] = ((Character) value).charValue();
        } else if (array instanceof boolean[]) {
            ((boolean[]) array)[index] = ((Boolean) value).booleanValue();
        } else if (array instanceof float[]) {
            ((float[]) array)[index] = ((Number) value).floatValue();
        } else if (array instanceof double[]) {
            ((double[]) array)[index] = ((Number) value).doubleValue();
        } else {
            throw new IllegalArgumentException("not an array");
        }
    }

    private static Object readByteView(byte[] array, int index, int viewType, boolean big) {
        switch (viewType) {
            case 0:
                return Short.valueOf(getShort(array, index, big));
            case 1:
                return Integer.valueOf(getInt(array, index, big));
            case 2:
                return Long.valueOf(getLong(array, index, big));
            case 3:
                return Character.valueOf((char) getShort(array, index, big));
            case 4:
                return Float.valueOf(Float.intBitsToFloat(getInt(array, index, big)));
            case 5:
                return Double.valueOf(Double.longBitsToDouble(getLong(array, index, big)));
            case 6:
                return Byte.valueOf(array[index]);
            default:
                return null;
        }
    }

    private static void writeByteView(byte[] array, int index, int viewType, boolean big, Object value) {
        switch (viewType) {
            case 0:
                putShort(array, index, ((Number) value).shortValue(), big);
                break;
            case 1:
                putInt(array, index, ((Number) value).intValue(), big);
                break;
            case 2:
                putLong(array, index, ((Number) value).longValue(), big);
                break;
            case 3:
                putShort(array, index, (short) ((Character) value).charValue(), big);
                break;
            case 4:
                putInt(array, index, Float.floatToIntBits(((Number) value).floatValue()), big);
                break;
            case 5:
                putLong(array, index, Double.doubleToLongBits(((Number) value).doubleValue()), big);
                break;
            case 6:
                array[index] = ((Number) value).byteValue();
                break;
            default:
                break;
        }
    }

    private static Object readBufferView(ByteBuffer buffer, int index, int viewType, boolean big) {
        switch (viewType) {
            case 0:
                return Short.valueOf((short) getShort(buffer, index, big));
            case 1:
                return Integer.valueOf(getInt(buffer, index, big));
            case 2:
                return Long.valueOf(getLong(buffer, index, big));
            case 3:
                return Character.valueOf((char) getShort(buffer, index, big));
            case 4:
                return Float.valueOf(Float.intBitsToFloat(getInt(buffer, index, big)));
            case 5:
                return Double.valueOf(Double.longBitsToDouble(getLong(buffer, index, big)));
            case 6:
                return Byte.valueOf(buffer.get(index));
            default:
                return null;
        }
    }

    private static void writeBufferView(ByteBuffer buffer, int index, int viewType, boolean big, Object value) {
        switch (viewType) {
            case 0:
                putShort(buffer, index, ((Number) value).shortValue(), big);
                break;
            case 1:
                putInt(buffer, index, ((Number) value).intValue(), big);
                break;
            case 2:
                putLong(buffer, index, ((Number) value).longValue(), big);
                break;
            case 3:
                putShort(buffer, index, (short) ((Character) value).charValue(), big);
                break;
            case 4:
                putInt(buffer, index, Float.floatToIntBits(((Number) value).floatValue()), big);
                break;
            case 5:
                putLong(buffer, index, Double.doubleToLongBits(((Number) value).doubleValue()), big);
                break;
            case 6:
                buffer.put(index, ((Number) value).byteValue());
                break;
            default:
                break;
        }
    }

    private static short getShort(byte[] array, int index, boolean big) {
        int b0 = array[index] & 0xFF;
        int b1 = array[index + 1] & 0xFF;
        return (short) (big ? (b0 << 8) | b1 : (b1 << 8) | b0);
    }

    private static int getInt(byte[] array, int index, boolean big) {
        int result = 0;
        for (int i = 0; i < 4; ++i) {
            int b = array[index + i] & 0xFF;
            if (big) {
                result = (result << 8) | b;
            } else {
                result |= b << (i * 8);
            }
        }
        return result;
    }

    private static long getLong(byte[] array, int index, boolean big) {
        long result = 0;
        for (int i = 0; i < 8; ++i) {
            long b = array[index + i] & 0xFF;
            if (big) {
                result = (result << 8) | b;
            } else {
                result |= b << (i * 8);
            }
        }
        return result;
    }

    private static void putShort(byte[] array, int index, short value, boolean big) {
        if (big) {
            array[index] = (byte) (value >>> 8);
            array[index + 1] = (byte) value;
        } else {
            array[index] = (byte) value;
            array[index + 1] = (byte) (value >>> 8);
        }
    }

    private static void putInt(byte[] array, int index, int value, boolean big) {
        for (int i = 0; i < 4; ++i) {
            int shift = big ? (3 - i) * 8 : i * 8;
            array[index + i] = (byte) (value >>> shift);
        }
    }

    private static void putLong(byte[] array, int index, long value, boolean big) {
        for (int i = 0; i < 8; ++i) {
            int shift = big ? (7 - i) * 8 : i * 8;
            array[index + i] = (byte) (value >>> shift);
        }
    }

    private static short getShort(ByteBuffer buffer, int index, boolean big) {
        int b0 = buffer.get(index) & 0xFF;
        int b1 = buffer.get(index + 1) & 0xFF;
        return (short) (big ? (b0 << 8) | b1 : (b1 << 8) | b0);
    }

    private static int getInt(ByteBuffer buffer, int index, boolean big) {
        int result = 0;
        for (int i = 0; i < 4; ++i) {
            int b = buffer.get(index + i) & 0xFF;
            if (big) {
                result = (result << 8) | b;
            } else {
                result |= b << (i * 8);
            }
        }
        return result;
    }

    private static long getLong(ByteBuffer buffer, int index, boolean big) {
        long result = 0;
        for (int i = 0; i < 8; ++i) {
            long b = buffer.get(index + i) & 0xFF;
            if (big) {
                result = (result << 8) | b;
            } else {
                result |= b << (i * 8);
            }
        }
        return result;
    }

    private static void putShort(ByteBuffer buffer, int index, short value, boolean big) {
        if (big) {
            buffer.put(index, (byte) (value >>> 8));
            buffer.put(index + 1, (byte) value);
        } else {
            buffer.put(index, (byte) value);
            buffer.put(index + 1, (byte) (value >>> 8));
        }
    }

    private static void putInt(ByteBuffer buffer, int index, int value, boolean big) {
        for (int i = 0; i < 4; ++i) {
            int shift = big ? (3 - i) * 8 : i * 8;
            buffer.put(index + i, (byte) (value >>> shift));
        }
    }

    private static void putLong(ByteBuffer buffer, int index, long value, boolean big) {
        for (int i = 0; i < 8; ++i) {
            int shift = big ? (7 - i) * 8 : i * 8;
            buffer.put(index + i, (byte) (value >>> shift));
        }
    }
}
