package org.example.mdlp.auth.crypto;

public interface CodeSigner {
    String sign(String code);
}
