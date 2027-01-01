package org.teavm.classlib.java.net;

public final class TInet6Address extends TInetAddress {
    private final int scopeId;
    private final java.net.NetworkInterface scopedInterface;

    TInet6Address(String hostName, byte[] address) {
        this(hostName, address, 0, null);
    }

    private TInet6Address(String hostName, byte[] address, int scopeId,
            java.net.NetworkInterface scopedInterface) {
        super(hostName, address);
        this.scopeId = scopeId;
        this.scopedInterface = scopedInterface;
    }

    public static TInet6Address getByAddress(String host, byte[] addr, int scopeId) throws TUnknownHostException {
        return new TInet6Address(host, addr, scopeId, null);
    }

    public static TInet6Address getByAddress(String host, byte[] addr, java.net.NetworkInterface nif)
            throws TUnknownHostException {
        return new TInet6Address(host, addr, 0, nif);
    }

    public int getScopeId() {
        return scopeId;
    }

    public java.net.NetworkInterface getScopedInterface() {
        return scopedInterface;
    }
}
