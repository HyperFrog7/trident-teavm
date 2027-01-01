package org.teavm.classlib.java.util;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Scanner;

public class TScanner implements Iterator<String>, Closeable {
    private final StringBuilder text = new StringBuilder();
    private int pos;

    public TScanner(InputStream source) {
        this(new java.io.InputStreamReader(source));
    }

    public TScanner(File source) throws IOException {
        this(new java.io.StringReader(readFile(source.toPath())));
    }

    public TScanner(Path source) throws IOException {
        this(new java.io.StringReader(readFile(source)));
    }

    public TScanner(String source) {
        text.append(source);
    }

    public TScanner(Readable source) {
        try {
            if (source instanceof Reader) {
                char[] buf = new char[4096];
                int n;
                Reader r = (Reader) source;
                while ((n = r.read(buf)) > 0) {
                    text.append(buf, 0, n);
                }
            } else if (source != null) {
                java.nio.CharBuffer cb = java.nio.CharBuffer.allocate(4096);
                while (source.read(cb) > 0) {
                    cb.flip();
                    text.append(cb);
                    cb.clear();
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String readFile(Path path) throws IOException {
        if (path == null) {
            throw new IOException("no path");
        }
        return new String(java.nio.file.Files.readAllBytes(path));
    }

    private String nextToken() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
        if (pos >= text.length()) {
            throw new java.util.NoSuchElementException();
        }
        int start = pos;
        while (pos < text.length() && !Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
        return text.substring(start, pos);
    }

    @Override
    public boolean hasNext() {
        int p = pos;
        while (p < text.length() && Character.isWhitespace(text.charAt(p))) {
            p++;
        }
        return p < text.length();
    }

    @Override
    public String next() {
        return nextToken();
    }

    public String nextLine() {
        if (pos >= text.length()) {
            throw new java.util.NoSuchElementException();
        }
        int nl = text.indexOf("\n", pos);
        String line;
        if (nl < 0) {
            line = text.substring(pos);
            pos = text.length();
        } else {
            line = text.substring(pos, nl);
            pos = nl + 1;
        }
        if (line.endsWith("\r")) {
            line = line.substring(0, line.length() - 1);
        }
        return line;
    }

    public String nextLine(String pattern) {
        return nextLine();
    }

    public boolean hasNextLine() {
        return pos < text.length();
    }

    public int nextInt() {
        return Integer.parseInt(nextToken());
    }

    public int nextInt(int radix) {
        return Integer.parseInt(nextToken(), radix);
    }

    public long nextLong() {
        return Long.parseLong(nextToken());
    }

    public double nextDouble() {
        return Double.parseDouble(nextToken());
    }

    public float nextFloat() {
        return Float.parseFloat(nextToken());
    }

    public boolean nextBoolean() {
        return Boolean.parseBoolean(nextToken());
    }

    public TScanner useLocale(java.util.Locale locale) {
        return this;
    }

    public void close() {
    }

    public void remove() {
        throw new UnsupportedOperationException();
    }
}
