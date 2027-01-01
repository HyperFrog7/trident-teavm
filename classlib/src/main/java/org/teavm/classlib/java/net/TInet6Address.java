package org.teavm.classlib.java.net;

public final class TInet6Address extends TInetAddress {
    TInet6Address(String hostName, byte[] address) {
        super(hostName, address);
    }

    public static TInet6Address getByAddress(String host, byte[] addr, int scopeId) throws TUnknownHostException {
        return new TInet6Address(host, addr);
    }

    public static TInet6Address getByAddress(String host, byte[] addr, java.net.NetworkInterface nif)
            throws TUnknownHostException {
        return new TInet6Address(host, addr);
    }
}
