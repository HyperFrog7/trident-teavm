package org.teavm.classlib.java.text;

import org.teavm.classlib.java.lang.TString;

public final class TStringCharacterIterator implements TCharacterIterator {
    private String text;
    private int begin;
    private int end;
    private int index;

    public TStringCharacterIterator(String text) {
        this(text, 0);
    }

    public TStringCharacterIterator(String text, int index) {
        this(text, 0, text.length(), index);
    }

    public TStringCharacterIterator(String text, int begin, int end, int index) {
        if (text == null) {
            throw new NullPointerException();
        }
        if (begin < 0 || end > text.length() || begin > end || index < begin || index > end) {
            throw new IllegalArgumentException();
        }
        this.text = text;
        this.begin = begin;
        this.end = end;
        this.index = index;
    }

    @Override
    public char first() {
        index = begin;
        return current();
    }

    @Override
    public char last() {
        index = end > begin ? end - 1 : end;
        return current();
    }

    @Override
    public char current() {
        return index < end ? text.charAt(index) : DONE;
    }

    @Override
    public char next() {
        if (index < end) {
            index++;
            return current();
        }
        return DONE;
    }

    @Override
    public char previous() {
        if (index > begin) {
            index--;
            return current();
        }
        return DONE;
    }

    @Override
    public char setIndex(int position) {
        if (position < begin || position > end) {
            throw new IllegalArgumentException();
        }
        index = position;
        return current();
    }

    @Override
    public int getBeginIndex() {
        return begin;
    }

    @Override
    public int getEndIndex() {
        return end;
    }

    @Override
    public int getIndex() {
        return index;
    }

    @Override
    public Object clone() {
        try {
            return super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    public char setText(TString text) {
        this.text = (String) (Object) text;
        begin = 0;
        end = this.text.length();
        index = 0;
        return current();
    }
}
