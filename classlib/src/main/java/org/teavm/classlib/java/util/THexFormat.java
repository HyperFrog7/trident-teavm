package org.teavm.classlib.java.util;

/** Browser implementation of the HexFormat value type. */
public final class THexFormat {
    private static final THexFormat DEFAULT = new THexFormat(false, "", "", "");
    private final boolean upperCase;
    private final String prefix;
    private final String suffix;
    private final String delimiter;

    private THexFormat(boolean upperCase, String prefix, String suffix, String delimiter) {
        this.upperCase = upperCase;
        this.prefix = prefix;
        this.suffix = suffix;
        this.delimiter = delimiter;
    }

    public static THexFormat of() {
        return DEFAULT;
    }

    public THexFormat withUpperCase() {
        return upperCase ? this : new THexFormat(true, prefix, suffix, delimiter);
    }

    public THexFormat withLowerCase() {
        return !upperCase ? this : new THexFormat(false, prefix, suffix, delimiter);
    }

    public THexFormat withPrefix(String prefix) {
        return new THexFormat(upperCase, prefix, suffix, delimiter);
    }

    public THexFormat withSuffix(String suffix) {
        return new THexFormat(upperCase, prefix, suffix, delimiter);
    }

    public THexFormat withDelimiter(String delimiter) {
        return new THexFormat(upperCase, prefix, suffix, delimiter);
    }

    private char digit(int nibble) {
        return (char) (nibble < 10 ? '0' + nibble : (upperCase ? 'A' : 'a') + nibble - 10);
    }

    public String toHexDigits(byte value) {
        return toHexDigits((long) (value & 0xFF), 2);
    }

    public String toHexDigits(int value) {
        return toHexDigits((long) value & 0xFFFFFFFFL, 8);
    }

    public String toHexDigits(long value) {
        return toHexDigits(value, 16);
    }

    public String toHexDigits(long value, int digits) {
        if (digits < 0 || digits > 16) {
            throw new IllegalArgumentException("digits");
        }
        char[] chars = new char[digits];
        for (int i = digits - 1; i >= 0; i--) {
            chars[i] = digit((int) value & 0xF);
            value >>>= 4;
        }
        return prefix + new String(chars) + suffix;
    }

    public String formatHex(byte[] bytes) {
        return formatHex(bytes, 0, bytes.length);
    }

    public String formatHex(byte[] bytes, int fromIndex, int toIndex) {
        StringBuilder out = new StringBuilder();
        out.append(prefix);
        for (int i = fromIndex; i < toIndex; i++) {
            if (i > fromIndex && !delimiter.isEmpty()) {
                out.append(delimiter);
            }
            byte value = bytes[i];
            out.append(digit((value >>> 4) & 0xF)).append(digit(value & 0xF));
        }
        out.append(suffix);
        return out.toString();
    }

    public byte[] parseHex(CharSequence string) {
        return parseHex(string, 0, string.length());
    }

    public byte[] parseHex(CharSequence string, int fromIndex, int toIndex) {
        if (!prefix.isEmpty() && string.subSequence(fromIndex, fromIndex + prefix.length()).toString().equals(prefix)) {
            fromIndex += prefix.length();
        }
        if (!suffix.isEmpty() && toIndex >= suffix.length()
                && string.subSequence(toIndex - suffix.length(), toIndex).toString().equals(suffix)) {
            toIndex -= suffix.length();
        }
        int delimiterLength = delimiter.length();
        int length = 0;
        byte[] output = new byte[Math.max(0, (toIndex - fromIndex) / 2 + 1)];
        int pending = -1;
        for (int i = fromIndex; i < toIndex;) {
            if (delimiterLength > 0 && i + delimiterLength <= toIndex
                    && string.subSequence(i, i + delimiterLength).toString().equals(delimiter)) {
                if (pending >= 0 || output.length == length) {
                    throw new NumberFormatException("Malformed hexadecimal sequence");
                }
                i += delimiterLength;
                continue;
            }
            int value = Character.digit(string.charAt(i), 16);
            if (value < 0) {
                throw new NumberFormatException("Malformed hexadecimal sequence");
            }
            if (pending < 0) {
                pending = value;
            } else {
                if (length == output.length) {
                    byte[] grown = new byte[output.length * 2 + 1];
                    System.arraycopy(output, 0, grown, 0, length);
                    output = grown;
                }
                output[length++] = (byte) ((pending << 4) | value);
                pending = -1;
            }
            i++;
        }
        if (pending >= 0) {
            throw new NumberFormatException("Malformed hexadecimal sequence");
        }
        byte[] result = new byte[length];
        System.arraycopy(output, 0, result, 0, length);
        return result;
    }

    public static int fromHexDigits(CharSequence string) {
        return fromHexDigits(string, 0, string.length());
    }

    public static int fromHexDigits(CharSequence string, int fromIndex, int toIndex) {
        long value = 0;
        for (int i = fromIndex; i < toIndex; i++) {
            int digit = Character.digit(string.charAt(i), 16);
            if (digit < 0) {
                throw new NumberFormatException("Malformed hexadecimal sequence");
            }
            value = (value << 4) | digit;
        }
        if (value > 0xFFFFFFFFL) {
            throw new NumberFormatException("Too many hexadecimal digits");
        }
        return (int) value;
    }

    public static long fromHexDigitsToLong(CharSequence string, int fromIndex, int toIndex) {
        long value = 0;
        for (int i = fromIndex; i < toIndex; i++) {
            int digit = Character.digit(string.charAt(i), 16);
            if (digit < 0) {
                throw new NumberFormatException("Malformed hexadecimal sequence");
            }
            value = (value << 4) | digit;
        }
        return value;
    }

    public static long fromHexDigitsToLong(CharSequence string) {
        return fromHexDigitsToLong(string, 0, string.length());
    }
}
