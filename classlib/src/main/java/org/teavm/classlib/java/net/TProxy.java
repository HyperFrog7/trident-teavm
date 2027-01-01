package org.teavm.classlib.java.net;

public class TProxy implements java.io.Serializable {
    public enum Type {
        DIRECT,
        HTTP,
        SOCKS
    }

    public static final TProxy NO_PROXY = new TProxy(Type.DIRECT, null);
    private final Type type;
    private final TSocketAddress sa;

    protected TProxy(Type type, TSocketAddress sa) {
        if (type == null) {
            throw new IllegalArgumentException("type can't be null");
        }
        if (type == Type.DIRECT && sa != null) {
            throw new IllegalArgumentException("direct proxy can't have address");
        }
        this.type = type;
        this.sa = sa;
    }

    public Type type() {
        return type;
    }

    public TSocketAddress address() {
        return sa;
    }

    @Override
    public String toString() {
        return "Proxy[" + type + (sa != null ? "," + sa : "") + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof TProxy)) {
            return false;
        }
        TProxy other = (TProxy) obj;
        return type == other.type && (sa == null ? other.sa == null : sa.equals(other.sa));
    }

    @Override
    public int hashCode() {
        return type.hashCode() + (sa == null ? 0 : sa.hashCode());
    }
}
