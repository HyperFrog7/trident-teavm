package org.teavm.classlib.java.net;

import java.io.IOException;

public class TSocketException extends IOException {
    private static final long serialVersionUID = -7419323845907769828L;

    public TSocketException() {
    }

    public TSocketException(String msg) {
        super(msg);
    }

    public TSocketException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
