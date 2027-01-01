package org.teavm.classlib.java.lang;

import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

public final class TStackWalker {
    private static final TStackWalker INSTANCE = new TStackWalker();

    public enum Option {
        RETAIN_CLASS_REFERENCE,
        SHOW_REFLECT_FRAMES,
        SHOW_HIDDEN_FRAMES
    }

    public interface StackFrame {
        String getClassName();
        String getMethodName();
        String getFileName();
        int getLineNumber();
        Class<?> getDeclaringClass();
        boolean isNativeMethod();
        StackTraceElement toStackTraceElement();
    }

    private TStackWalker() {
    }

    public static TStackWalker getInstance() {
        return INSTANCE;
    }

    public static TStackWalker getInstance(Option option) {
        return INSTANCE;
    }

    public static TStackWalker getInstance(Set<Option> options) {
        return INSTANCE;
    }

    public static TStackWalker getInstance(Set<Option> options, int estimateDepth) {
        return INSTANCE;
    }

    public Class<?> getCallerClass() {
        return Object.class;
    }

    public <T> T walk(Function<? super Stream<StackFrame>, ? extends T> function) {
        return function.apply(Stream.<StackFrame>empty());
    }

    public void forEach(Consumer<? super StackFrame> action) {
    }
}
