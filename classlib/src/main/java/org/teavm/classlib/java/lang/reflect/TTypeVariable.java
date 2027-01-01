package org.teavm.classlib.java.lang.reflect;

import org.teavm.classlib.java.lang.TClass;

public interface TTypeVariable<D extends TGenericDeclaration> extends TType {
    TType[] getBounds();
    D getGenericDeclaration();
    String getName();
}
