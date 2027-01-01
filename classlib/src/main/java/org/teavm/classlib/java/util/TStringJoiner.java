package org.teavm.classlib.java.util;

import java.util.Iterator;
import java.util.StringJoiner;

public class TStringJoiner {
    private final String delimiter;
    private final String prefix;
    private final String suffix;
    private final StringBuilder sb = new StringBuilder();
    private boolean empty = true;

    public TStringJoiner(CharSequence delimiter) {
        this(delimiter, "", "");
    }

    public TStringJoiner(CharSequence delimiter, CharSequence prefix, CharSequence suffix) {
        this.delimiter = String.valueOf(delimiter);
        this.prefix = String.valueOf(prefix);
        this.suffix = String.valueOf(suffix);
    }

    public TStringJoiner add(CharSequence newElement) {
        if (empty) {
            sb.append(prefix);
            empty = false;
        } else {
            sb.append(delimiter);
        }
        sb.append(newElement);
        return this;
    }

    public TStringJoiner merge(StringJoiner other) {
        if (other != null) {
            String text = other.toString();
            if (!text.isEmpty()) {
                add(text);
            }
        }
        return this;
    }

    public int length() {
        return empty ? prefix.length() + suffix.length() : sb.length() + suffix.length();
    }

    public String toString() {
        return empty ? prefix + suffix : sb.toString() + suffix;
    }

    public CharSequence subSequence(int start, int end) {
        return toString().subSequence(start, end);
    }
}
