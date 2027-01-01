package org.teavm.classlib.java.io;

import java.io.Serializable;

public class TObjectStreamField implements Comparable<Object> {
    private final String name;
    private final Class<?> type;

    public TObjectStreamField(String name, Class<?> type) {
        this.name = name;
        this.type = type;
    }

    public String getName() { return name; }
    public Class<?> getType() { return type; }
    public char getTypeCode() { return type == int.class ? 'I' : type == long.class ? 'J' : type == byte.class ? 'B' : type == boolean.class ? 'Z' : type == char.class ? 'C' : type == short.class ? 'S' : type == float.class ? 'F' : type == double.class ? 'D' : 'L'; }
    public String getTypeString() { return type == null ? "L" : "L" + type.getName().replace('.', '/') + ";"; }
    public boolean isPrimitive() { return type != null && type.isPrimitive(); }
    public boolean isUnshared() { return false; }
    public int getOffset() { return 0; }
    @Override public int compareTo(Object other) { return name.compareTo(((TObjectStreamField) other).name); }
    @Override public String toString() { return name + " " + type; }
}
