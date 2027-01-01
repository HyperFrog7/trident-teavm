package org.teavm.classlib.java.lang.reflect;

public interface TWildcardType extends TType {
    TType[] getUpperBounds();
    TType[] getLowerBounds();
}
