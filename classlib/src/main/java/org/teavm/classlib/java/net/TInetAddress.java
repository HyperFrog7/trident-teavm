package org.teavm.classlib.java.net;

public class TInetAddress implements java.io.Serializable {
    private final String hostName;
    private final byte[] address;

    TInetAddress(String hostName, byte[] address) {
        if (address == null) {
            throw new NullPointerException("address");
        }
        this.hostName = hostName;
        this.address = address.clone();
    }

    private static TInetAddress fromAddress(String hostName, byte[] address) {
        if (address.length == 4) {
            return new TInet4Address(hostName, address);
        }
        if (address.length == 16) {
            return new TInet6Address(hostName, address);
        }
        throw new IllegalArgumentException("Invalid address length: " + address.length);
    }

    public static TInetAddress getByName(String host) throws TUnknownHostException {
        if (host == null) {
            throw new TUnknownHostException("null host");
        }
        return fromAddress(host, new byte[] {127, 0, 0, 1});
    }

    public static TInetAddress[] getAllByName(String host) throws TUnknownHostException {
        return new TInetAddress[] {getByName(host)};
    }

    public static TInetAddress getByAddress(byte[] addr) throws TUnknownHostException {
        return fromAddress("localhost", addr);
    }

    public static TInetAddress getByAddress(String host, byte[] addr) throws TUnknownHostException {
        return fromAddress(host, addr);
    }

    public static TInetAddress getLocalHost() throws TUnknownHostException {
        return fromAddress("localhost", new byte[] {127, 0, 0, 1});
    }

    public String getHostName() { return hostName; }
    public String getCanonicalHostName() { return hostName; }
    public String getHostAddress() {
        if (address.length == 4) {
            return (address[0] & 255) + "." + (address[1] & 255) + "." + (address[2] & 255) + "." + (address[3] & 255);
        }
        if (address.length == 16) {
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < 16; i += 2) {
                if (i > 0) out.append(':');
                int group = ((address[i] & 255) << 8) | (address[i + 1] & 255);
                out.append(Integer.toHexString(group));
            }
            return out.toString();
        }
        return "localhost";
    }
    public byte[] getAddress() { return address.clone(); }
    public boolean isLoopbackAddress() {
        if (address.length == 4) {
            return address[0] == 127;
        }
        if (address.length == 16) {
            for (int i = 0; i < 15; i++) {
                if (address[i] != 0) return false;
            }
            return address[15] == 1;
        }
        return false;
    }
    public boolean isLinkLocalAddress() { return false; }
    public boolean isSiteLocalAddress() { return false; }
    public boolean isAnyLocalAddress() { return false; }
    public boolean isMulticastAddress() {
        if (address.length == 4) {
            return (address[0] & 240) == 224;
        }
        if (address.length == 16) {
            return (address[0] & 255) == 255;
        }
        return false;
    }
    @Override public int hashCode() { return java.util.Arrays.hashCode(address); }
    @Override public boolean equals(Object other) {
        return other instanceof TInetAddress && java.util.Arrays.equals(address, ((TInetAddress) other).address);
    }
    @Override public String toString() { return hostName + "/" + getHostAddress(); }
}
