package org.example.mdlp.auth.crypto;

import org.example.mdlp.auth.model.MdlpAuthException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
@ConditionalOnProperty(prefix = "mdlp.api", name = "signer-mode", havingValue = "fake", matchIfMissing = true)
public class FakeCodeSigner implements CodeSigner {
    @Override
    public String signDetachedBase64(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new MdlpAuthException("code is required for signing");
        }
        String fakePkcs7Payload = "fake-detached-pkcs7-signature:" + code;
        return Base64.getEncoder().encodeToString(fakePkcs7Payload.getBytes(StandardCharsets.UTF_8));
    }
}
