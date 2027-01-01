package org.teavm.classlib.java.util.zip;

/** CRC-32C (Castagnoli) checksum using the reflected polynomial 0x82F63B78. */
public class TCRC32C implements TChecksum {
    private static final int POLYNOMIAL = 0x82F63B78;
    private static final int[] TABLE = buildTable();

    private int crc = 0xFFFFFFFF;
    private long tbytes;

    private static int[] buildTable() {
        int[] table = new int[256];
        for (int i = 0; i < 256; i++) {
            int value = i;
            for (int bit = 0; bit < 8; bit++) {
                value = (value & 1) != 0 ? (value >>> 1) ^ POLYNOMIAL : value >>> 1;
            }
            table[i] = value;
        }
        return table;
    }

    @Override
    public long getValue() {
        return (crc ^ 0xFFFFFFFFL) & 0xFFFFFFFFL;
    }

    @Override
    public void reset() {
        crc = 0xFFFFFFFF;
        tbytes = 0;
    }

    @Override
    public void update(int val) {
        crc = TABLE[(crc ^ val) & 0xFF] ^ (crc >>> 8);
        tbytes++;
    }

    public void update(byte[] buf) {
        update(buf, 0, buf.length);
    }

    @Override
    public void update(byte[] buf, int off, int nbytes) {
        if (off < 0 || nbytes < 0 || off > buf.length - nbytes) {
            throw new ArrayIndexOutOfBoundsException();
        }
        int value = crc;
        for (int i = 0; i < nbytes; i++) {
            value = TABLE[(value ^ buf[off + i]) & 0xFF] ^ (value >>> 8);
        }
        crc = value;
        tbytes += nbytes;
    }

    public long getBytesRead() {
        return tbytes;
    }
}
