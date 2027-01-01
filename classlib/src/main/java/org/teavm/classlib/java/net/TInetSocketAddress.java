package org.teavm.classlib.java.net;

public class TInetSocketAddress extends TSocketAddress {
    private final String hostname;
    private final int port;

    public TInetSocketAddress(String hostname, int port) {
        if (hostname == null) {
            throw new IllegalArgumentException("hostname can't be null");
        }
        if (port < 0 || port > 65535) {
            throw new IllegalArgumentException("port out of range:" + port);
        }
        this.hostname = hostname;
        this.port = port;
    }

    public TInetSocketAddress(int port) {
        this("0.0.0.0", port);
    }

    public TInetSocketAddress(TInetAddress addr, int port) {
        this(addr == null ? "0.0.0.0" : addr.getHostName(), port);
    }

    public String getHostName() {
        return hostname;
    }

    public boolean isUnresolved() {
        return false;
    }

    public int getPort() {
        return port;
    }

    public String getHostString() {
        return hostname;
    }

    public TInetAddress getAddress() {
        return null;
    }

    @Override
    public int hashCode() {
        return hostname.hashCode() + port;
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof TInetSocketAddress)) {
            return false;
        }
        TInetSocketAddress addr = (TInetSocketAddress) other;
        return addr.port == port && addr.hostname.equals(hostname);
    }

    @Override
    public String toString() {
        return hostname + ":" + port;
    }
}
