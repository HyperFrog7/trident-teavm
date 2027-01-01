package org.teavm.classlib.java.lang.reflect;

import org.teavm.classlib.java.lang.TClass;

public interface TParameterizedType extends TType {
    TType[] getActualTypeArguments();
    TType getRawType();
    TType getOwnerType();
}
