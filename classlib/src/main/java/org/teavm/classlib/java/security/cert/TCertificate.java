package org.teavm.classlib.java.security.cert;

import java.security.cert.Certificate;

public abstract class TCertificate {
    protected TCertificate() {
    }

    public byte[] getEncoded() throws java.security.cert.CertificateEncodingException {
        throw new java.security.cert.CertificateEncodingException("unsupported");
    }

    public String getType() {
        return "X.509";
    }

    public String toString() {
        return getType();
    }
}
