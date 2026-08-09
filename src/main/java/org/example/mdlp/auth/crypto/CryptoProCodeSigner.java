package org.example.mdlp.auth.crypto;

import org.example.mdlp.auth.model.MdlpAuthException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "mdlp.api", name = "signer-mode", havingValue = "cryptopro")
public class CryptoProCodeSigner implements CodeSigner {
    @Override
    public String signDetachedBase64(String code) {
        throw new MdlpAuthException(
                "CryptoPro signing is not implemented in this training example. "
                        + "The real implementation must create a detached PKCS7 signature in BASE64."
        );
    }
}
