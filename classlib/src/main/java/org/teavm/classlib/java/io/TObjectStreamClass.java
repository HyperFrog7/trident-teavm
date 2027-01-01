package org.teavm.classlib.java.io;

public class TObjectStreamClass implements java.io.Serializable {
    public static TObjectStreamClass lookup(Class<?> cl) {
        return new TObjectStreamClass();
    }

    public String getName() {
        return "";
    }

    public Class<?> forClass() {
        return null;
    }

    public java.io.Serializable newInstance() throws java.io.ObjectStreamException {
        throw new java.io.InvalidObjectException("object serialization unavailable");
    }

    public java.lang.reflect.Field getField(String name) {
        return null;
    }
}
