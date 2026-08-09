package org.example.mdlp.auth.crypto;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class FakeCodeSigner implements CodeSigner {
    @Override
    public String sign(String code) {
        return Base64.getEncoder().encodeToString(("FAKE-PKCS7:" + code).getBytes(StandardCharsets.UTF_8));
    }
}
