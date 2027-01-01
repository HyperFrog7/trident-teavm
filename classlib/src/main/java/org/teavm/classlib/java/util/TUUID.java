package org.teavm.classlib.java.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.teavm.classlib.PlatformDetector;

public class TUUID {
    private long mostSigBits;
    private long leastSigBits;

    public TUUID(long mostSigBits, long leastSigBits) {
        this.mostSigBits = mostSigBits;
        this.leastSigBits = leastSigBits;
    }

    private TUUID(String value) {
        String[] parts = value.split("-");
        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid UUID string: " + value);
        }
        String joined = parts[0] + parts[1] + parts[2] + parts[3] + parts[4];
        if (joined.length() != 32) {
            throw new IllegalArgumentException("Invalid UUID string: " + value);
        }
        long most = 0;
        long least = 0;
        for (int i = 0; i < 16; i++) {
            int hi = Character.digit(joined.charAt(i * 2), 16);
            int lo = Character.digit(joined.charAt(i * 2 + 1), 16);
            if (hi < 0 || lo < 0) {
                throw new IllegalArgumentException("Invalid UUID string: " + value);
            }
            long byteValue = (hi << 4) | lo;
            if (i < 8) {
                most = (most << 8) | byteValue;
            } else {
                least = (least << 8) | byteValue;
            }
        }
        this.mostSigBits = most;
        this.leastSigBits = least;
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof TUUID) {
            TUUID other = (TUUID) o;
            return mostSigBits == other.mostSigBits && leastSigBits == other.leastSigBits;
        }
        return false;
    }

    @Override
    public int hashCode() {
        long hilo = mostSigBits ^ leastSigBits;
        return (int) (hilo >> 32) ^ (int) hilo;
    }

    @Override
    public String toString() {
        return formatHex(mostSigBits) + "-" + formatHex(mostSigBits >>> 16 & 0xFFFF, 4) + "-"
                + formatHex(mostSigBits >>> 32 & 0xFFFF, 4) + "-"
                + formatHex(leastSigBits >>> 48 & 0xFFFF, 4) + "-"
                + formatHex(leastSigBits & 0xFFFFFFFFFFFFL, 12);
    }

    private static String formatHex(long value) {
        return formatHex(value, 16);
    }

    private static String formatHex(long value, int digits) {
        char[] chars = new char[digits];
        for (int i = digits - 1; i >= 0; i--) {
            int nibble = (int) (value & 0xF);
            chars[i] = (char) (nibble < 10 ? '0' + nibble : 'a' + nibble - 10);
            value >>>= 4;
        }
        return new String(chars);
    }

    public static TUUID randomUUID() {
        if (PlatformDetector.isJavaScript() && org.teavm.jso.crypto.Crypto.isSupported()) {
            return new TUUID(org.teavm.jso.crypto.Crypto.current().randomUUID());
        }
        long most = (long) (Math.random() * 0x100000000L) << 32 | (long) (Math.random() * 0x100000000L);
        long least = (long) (Math.random() * 0x100000000L) << 32 | (long) (Math.random() * 0x100000000L);
        most = (most & 0xFFFFFFFFFFFF0FFFL) | 0x0000000000004000L;
        least = (least & 0x3FFFFFFFFFFFFFFFL) | 0x8000000000000000L;
        return new TUUID(most, least);
    }

    public static TUUID fromString(String value) {
        return new TUUID(value);
    }

    public static TUUID nameUUIDFromBytes(byte[] name) {
        byte[] digest;
        try {
            digest = MessageDigest.getInstance("MD5").digest(name);
        } catch (NoSuchAlgorithmException e) {
            throw new InternalError("MD5 not supported", e);
        }
        digest[6] = (byte) ((digest[6] & 0x0F) | 0x30);
        digest[8] = (byte) ((digest[8] & 0x3F) | 0x80);
        long most = 0;
        long least = 0;
        for (int i = 0; i < 8; i++) {
            most = (most << 8) | (digest[i] & 0xFFL);
        }
        for (int i = 8; i < 16; i++) {
            least = (least << 8) | (digest[i] & 0xFFL);
        }
        return new TUUID(most, least);
    }

    public long getMostSignificantBits() {
        return mostSigBits;
    }

    public long getLeastSignificantBits() {
        return leastSigBits;
    }

    public int version() {
        return (int) ((mostSigBits >> 12) & 0xF);
    }

    public int variant() {
        return (int) ((leastSigBits >>> (64 - (leastSigBits >>> 62))) & (leastSigBits >> 63));
    }

    public int clockSequence() {
        return (int) ((leastSigBits & 0x3FFF000000000000L) >>> 48);
    }

    public long node() {
        return leastSigBits & 0x0000FFFFFFFFFFFFL;
    }

    public long timestamp() {
        return mostSigBits & 0x0FFFFFFFFFFFFFFFL;
    }
}
