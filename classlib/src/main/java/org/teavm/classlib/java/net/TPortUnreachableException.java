package org.teavm.classlib.java.net;

public class TPortUnreachableException extends TSocketException {
    private static final long serialVersionUID = -2684770088802767216L;

    public TPortUnreachableException() {
    }

    public TPortUnreachableException(String msg) {
        super(msg);
    }
}
