package org.example.mdlp.auth.crypto;

public interface CodeSigner {
    String signDetachedBase64(String code);
}
