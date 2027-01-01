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

public class TMethodHandles {
    private static final Lookup LOOKUP = new Lookup();
    private static final Lookup PUBLIC_LOOKUP = new Lookup();

    public static Lookup lookup() {
        return LOOKUP;
    }

    public static Lookup publicLookup() {
        return PUBLIC_LOOKUP;
    }

    public static TMethodHandle constant(Class<?> type, Object value) {
        return new TMethodHandle();
    }

    public static TMethodHandle identity(Class<?> type) {
        return new TMethodHandle();
    }

    public static TMethodHandle insertArguments(TMethodHandle target, int pos, Object... values) {
        return new TMethodHandle();
    }

    public static TMethodHandle dropArguments(TMethodHandle target, int pos, Class<?>... valueTypes) {
        return new TMethodHandle();
    }

    public static TMethodHandle filterArguments(TMethodHandle target, int pos, TMethodHandle... filters) {
        return new TMethodHandle();
    }

    public static TMethodHandle collectArguments(TMethodHandle target, int pos, TMethodHandle filter) {
        return new TMethodHandle();
    }

    public static TMethodHandle filterReturnValue(TMethodHandle target, TMethodHandle filter) {
        return new TMethodHandle();
    }

    public static TMethodHandle foldArguments(TMethodHandle target, TMethodHandle combiner) {
        return new TMethodHandle();
    }

    public static TMethodHandle guardWithTest(TMethodHandle test, TMethodHandle target, TMethodHandle fallback) {
        return new TMethodHandle();
    }

    public static TMethodHandle permuteArguments(TMethodHandle target, TMethodType newType, int... reorder) {
        return new TMethodHandle();
    }

    public static TMethodHandle explicitCastArguments(TMethodHandle target, TMethodType newType) {
        return new TMethodHandle();
    }

    public static TMethodHandle arrayElementGetter(Class<?> arrayClass) {
        return new TMethodHandle();
    }

    public static TMethodHandle arrayElementSetter(Class<?> arrayClass) {
        return new TMethodHandle();
    }

    public static java.lang.invoke.VarHandle arrayElementVarHandle(Class<?> arrayClass) {
        return null;
    }

    public static java.lang.invoke.VarHandle byteArrayViewVarHandle(Class<?> viewArrayClass, java.nio.ByteOrder byteOrder) {
        return null;
    }

    public static java.lang.invoke.VarHandle byteBufferViewVarHandle(Class<?> viewArrayClass, java.nio.ByteOrder byteOrder) {
        return null;
    }

    public static java.lang.invoke.VarHandle insertCoordinates(java.lang.invoke.VarHandle target, int pos, Object... values) {
        return null;
    }

    public static java.lang.invoke.VarHandle dropCoordinates(java.lang.invoke.VarHandle target, int pos, Class<?>... valueTypes) {
        return null;
    }

    public static java.lang.invoke.VarHandle permuteCoordinates(java.lang.invoke.VarHandle target, java.util.List<Class<?>> newCoordinates,
            int... reorder) {
        return null;
    }

    public static final class Lookup {
        private Lookup() {
        }

        public Class<?> lookupClass() {
            return Object.class;
        }

        public int lookupModes() {
            return 0;
        }

        public Lookup in(Class<?> requestedLookupClass) {
            return this;
        }

        public TMethodHandle findStatic(Class<?> refc, String name, TMethodType type) throws NoSuchMethodException,
                IllegalAccessException {
            return new TMethodHandle();
        }

        public TMethodHandle findVirtual(Class<?> refc, String name, TMethodType type) throws NoSuchMethodException,
                IllegalAccessException {
            return new TMethodHandle();
        }

        public TMethodHandle findConstructor(Class<?> refc, TMethodType type) throws NoSuchMethodException,
                IllegalAccessException {
            return new TMethodHandle();
        }

        public TMethodHandle findSpecial(Class<?> refc, String name, TMethodType type, Class<?> specialCaller)
                throws NoSuchMethodException, IllegalAccessException {
            return new TMethodHandle();
        }

        public TMethodHandle findGetter(Class<?> refc, String name, Class<?> type) throws NoSuchFieldException,
                IllegalAccessException {
            return new TMethodHandle();
        }

        public TMethodHandle findStaticGetter(Class<?> refc, String name, Class<?> type) throws NoSuchFieldException,
                IllegalAccessException {
            return new TMethodHandle();
        }

        public TMethodHandle findSetter(Class<?> refc, String name, Class<?> type) throws NoSuchFieldException,
                IllegalAccessException {
            return new TMethodHandle();
        }

        public TMethodHandle findStaticSetter(Class<?> refc, String name, Class<?> type) throws NoSuchFieldException,
                IllegalAccessException {
            return new TMethodHandle();
        }

        public java.lang.invoke.VarHandle findVarHandle(Class<?> recv, String name, Class<?> type) throws NoSuchFieldException,
                IllegalAccessException {
            return null;
        }

        public java.lang.invoke.VarHandle findStaticVarHandle(Class<?> decl, String name, Class<?> type) throws NoSuchFieldException,
                IllegalAccessException {
            return null;
        }

        public java.lang.invoke.VarHandle unreflectVarHandle(java.lang.reflect.Field f) throws IllegalAccessException {
            return null;
        }

        public TMethodHandle bind(Object receiver, String name, TMethodType type) throws NoSuchMethodException,
                IllegalAccessException {
            return new TMethodHandle();
        }

        public TMethodHandle unreflect(java.lang.reflect.Method m) throws IllegalAccessException {
            return new TMethodHandle();
        }

        public TMethodHandle unreflectConstructor(java.lang.reflect.Constructor<?> c) throws IllegalAccessException {
            return new TMethodHandle();
        }

        public TMethodHandle unreflectGetter(java.lang.reflect.Field f) throws IllegalAccessException {
            return new TMethodHandle();
        }

        public TMethodHandle unreflectSetter(java.lang.reflect.Field f) throws IllegalAccessException {
            return new TMethodHandle();
        }

        public Class<?> defineClass(byte[] bytes) throws IllegalAccessException {
            throw new IllegalAccessException("Class definition is not supported in the browser runtime");
        }

        public Class<?> defineHiddenClass(byte[] bytes, boolean initialize, ClassOption... options)
                throws IllegalAccessException {
            throw new IllegalAccessException("Hidden classes are not supported in the browser runtime");
        }

        public Class<?> defineHiddenClassWithClassData(byte[] bytes, Object classData, boolean initialize,
                ClassOption... options) throws IllegalAccessException {
            throw new IllegalAccessException("Hidden classes are not supported in the browser runtime");
        }

        public enum ClassOption {
            NESTMATE, STRONG
        }
    }
}
