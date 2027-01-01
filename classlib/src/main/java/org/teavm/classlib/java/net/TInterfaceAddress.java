package org.teavm.classlib.java.net;

public class TInterfaceAddress {
    private final TInetAddress address;
    private final TInetAddress broadcast;
    private final short prefixLength;

    public TInterfaceAddress(TInetAddress address, TInetAddress broadcast, short prefixLength) {
        this.address = address;
        this.broadcast = broadcast;
        this.prefixLength = prefixLength;
    }

    public TInetAddress getAddress() {
        return address;
    }

    public TInetAddress getBroadcast() {
        return broadcast;
    }

    public short getNetworkPrefixLength() {
        return prefixLength;
    }
}
