package org.teavm.classlib.java.sql;

public class TTime extends java.util.Date {
    public TTime(long time) { super(time); }
    public TTime(int hour, int minute, int second) { super(70, 0, 1, hour, minute, second); }
    public static TTime valueOf(String s) { return new TTime(Long.parseLong(s)); }
    @Override public String toString() { return Long.toString(getTime()); }
}
