package org.teavm.classlib.java.sql;

public class TTimestamp extends java.util.Date {
    private int nanos;
    public TTimestamp(long time) { super(time); }
    public TTimestamp(int year, int month, int date, int hour, int minute, int second, int nano) {
        super(year, month, date, hour, minute, second);
        this.nanos = nano;
    }
    public int getNanos() { return nanos; }
    public void setNanos(int n) { this.nanos = n; }
    public static TTimestamp valueOf(String s) { return new TTimestamp(Long.parseLong(s)); }
    @Override public String toString() { return Long.toString(getTime()); }
}
