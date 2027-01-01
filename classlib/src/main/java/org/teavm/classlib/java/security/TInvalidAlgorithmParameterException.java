package org.teavm.classlib.java.security;

public class TInvalidAlgorithmParameterException extends TGeneralSecurityException {
    public TInvalidAlgorithmParameterException() {
        super();
    }

    public TInvalidAlgorithmParameterException(String message) {
        super(message);
    }

    public TInvalidAlgorithmParameterException(String message, Throwable cause) {
        super(message, cause);
    }

    public TInvalidAlgorithmParameterException(Throwable cause) {
        super(cause);
    }
}
