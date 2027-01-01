package org.teavm.classlib.java.net;

public class TInetAddress implements java.io.Serializable {
    private final String hostName;
    private final byte[] address;

    TInetAddress(String hostName, byte[] address) {
        this.hostName = hostName;
        this.address = address.clone();
    }

    public static TInetAddress getByName(String host) throws TUnknownHostException {
        if (host == null) {
            throw new TUnknownHostException("null host");
        }
        return new TInetAddress(host, new byte[] {127, 0, 0, 1});
    }

    public static TInetAddress[] getAllByName(String host) throws TUnknownHostException {
        return new TInetAddress[] {getByName(host)};
    }

    public static TInetAddress getByAddress(byte[] addr) throws TUnknownHostException {
        return new TInetAddress("localhost", addr);
    }

    public static TInetAddress getByAddress(String host, byte[] addr) throws TUnknownHostException {
        return new TInetAddress(host, addr);
    }

    public static TInetAddress getLocalHost() throws TUnknownHostException {
        return new TInetAddress("localhost", new byte[] {127, 0, 0, 1});
    }

    public String getHostName() { return hostName; }
    public String getCanonicalHostName() { return hostName; }
    public String getHostAddress() {
        if (address.length == 4) {
            return (address[0] & 255) + "." + (address[1] & 255) + "." + (address[2] & 255) + "." + (address[3] & 255);
        }
        return "localhost";
    }
    public byte[] getAddress() { return address.clone(); }
    public boolean isLoopbackAddress() { return true; }
    public boolean isLinkLocalAddress() { return false; }
    public boolean isSiteLocalAddress() { return false; }
    public boolean isAnyLocalAddress() { return false; }
    public boolean isMulticastAddress() { return false; }
    @Override public int hashCode() { return java.util.Arrays.hashCode(address); }
    @Override public boolean equals(Object other) {
        return other instanceof TInetAddress && java.util.Arrays.equals(address, ((TInetAddress) other).address);
    }
    @Override public String toString() { return hostName + "/" + getHostAddress(); }
}
