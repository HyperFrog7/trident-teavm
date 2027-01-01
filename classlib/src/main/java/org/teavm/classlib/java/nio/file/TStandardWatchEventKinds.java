package org.teavm.classlib.java.nio.file;

public final class TStandardWatchEventKinds {
    public static final TWatchEvent.Kind<Object> OVERFLOW = new KindImpl<Object>("OVERFLOW");
    public static final TWatchEvent.Kind<Object> ENTRY_CREATE = new KindImpl<Object>("ENTRY_CREATE");
    public static final TWatchEvent.Kind<Object> ENTRY_DELETE = new KindImpl<Object>("ENTRY_DELETE");
    public static final TWatchEvent.Kind<Object> ENTRY_MODIFY = new KindImpl<Object>("ENTRY_MODIFY");

    private TStandardWatchEventKinds() {
    }

    private static final class KindImpl<T> implements TWatchEvent.Kind<T> {
        private final String name;

        KindImpl(String name) {
            this.name = name;
        }

        @Override
        public String name() {
            return name;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Class<T> type() {
            return (Class<T>) (Class<?>) Object.class;
        }
    }
}
