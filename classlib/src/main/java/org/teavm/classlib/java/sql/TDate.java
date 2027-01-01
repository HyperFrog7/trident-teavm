package org.teavm.classlib.java.sql;

public class TDate extends java.util.Date {
    public TDate(long date) {
        super(date);
    }

    public TDate(int year, int month, int day) {
        super(year, month, day);
    }

    public static TDate valueOf(String s) {
        return new TDate(Long.parseLong(s));
    }

    @Override
    public String toString() {
        return Long.toString(getTime());
    }
}
