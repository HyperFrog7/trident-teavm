package org.teavm.classlib.java.nio.file;

public abstract class TFileStore {
    public abstract String name();

    public abstract String type();

    public abstract boolean isReadOnly();

    public abstract long getTotalSpace() throws java.io.IOException;

    public abstract long getUsableSpace() throws java.io.IOException;

    public abstract long getUnallocatedSpace() throws java.io.IOException;
}
