package org.teavm.classlib.java.nio.file;

public interface TWatchEvent<T> {
    interface Kind<T> {
        String name();

        Class<T> type();
    }

    interface Modifier {
        String name();
    }

    T context();

    Kind<T> kind();

    int count();
}
