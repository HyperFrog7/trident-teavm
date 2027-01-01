/*
 *  Copyright 2017 Alexey Andreev.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.teavm.classlib.java.lang.invoke;

import java.io.Serializable;

public final class TMethodType implements Serializable {
    private final Class<?> returnType;
    private final Class<?>[] parameterTypes;

    private TMethodType(Class<?> returnType, Class<?>[] parameterTypes) {
        this.returnType = returnType;
        this.parameterTypes = parameterTypes.clone();
    }

    public static TMethodType methodType(Class<?> rtype) {
        return new TMethodType(rtype, new Class<?>[0]);
    }

    public static TMethodType methodType(Class<?> rtype, Class<?> ptype0) {
        return new TMethodType(rtype, new Class<?>[] { ptype0 });
    }

    public static TMethodType methodType(Class<?> rtype, Class<?> ptype0, Class<?>... ptypes) {
        Class<?>[] all = new Class<?>[ptypes.length + 1];
        all[0] = ptype0;
        System.arraycopy(ptypes, 0, all, 1, ptypes.length);
        return new TMethodType(rtype, all);
    }

    public static TMethodType methodType(Class<?> rtype, Class<?>[] ptypes) {
        return new TMethodType(rtype, ptypes == null ? new Class<?>[0] : ptypes);
    }

    public static TMethodType methodType(Class<?> rtype, java.util.List<Class<?>> ptypes) {
        return new TMethodType(rtype, ptypes.toArray(new Class<?>[0]));
    }

    public static TMethodType genericMethodType(int objectArgCount) {
        return methodType(Object.class, new Class<?>[Math.max(0, objectArgCount)]);
    }

    public static TMethodType fromMethodDescriptorString(String descriptor, ClassLoader loader) {
        return methodType(void.class);
    }

    public Class<?> returnType() {
        return returnType;
    }

    public Class<?>[] parameterArray() {
        return parameterTypes.clone();
    }

    public int parameterCount() {
        return parameterTypes.length;
    }

    public Class<?> parameterType(int index) {
        return parameterTypes[index];
    }

    public TMethodType changeReturnType(Class<?> nrtype) {
        return new TMethodType(nrtype, parameterTypes);
    }

    public TMethodType wrap() {
        return this;
    }

    @Override
    public String toString() {
        return "(" + parameterTypes.length + " params) -> " + returnType;
    }
}
