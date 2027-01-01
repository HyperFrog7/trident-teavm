package org.teavm.classlib.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import org.teavm.classlib.ReflectionContext;
import org.teavm.classlib.ReflectionSupplier;
import org.teavm.model.ClassReader;
import org.teavm.model.FieldReader;

public class AllFieldsReflectionSupplier implements ReflectionSupplier {
    @Override
    public Collection<String> getAccessibleFields(ReflectionContext context, String className) {
        if (!usesReflection(className)) {
            return Collections.emptyList();
        }
        ClassReader cls = context.getClassSource().get(className);
        if (cls == null) {
            return Collections.emptyList();
        }
        var fields = new ArrayList<String>(cls.getFields().size());
        for (FieldReader field : cls.getFields()) {
            fields.add(field.getName());
        }
        return fields;
    }

    private static boolean usesReflection(String className) {
        return className.startsWith("com.google.")
                || className.startsWith("com.github.benmanes.caffeine.")
                || className.startsWith("io.netty.")
                || className.startsWith("org.jctools.");
    }
}
