package org.teavm.classlib.java.lang.management;

public interface TGarbageCollectorMXBean {
    long getCollectionCount();
    long getCollectionTime();
    String getName();
    String[] getMemoryPoolNames();
    boolean isValid();
}
