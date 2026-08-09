package org.example.mdlp.auth.service;

import org.example.mdlp.auth.client.MdlpAuthClient;
import org.example.mdlp.auth.config.MdlpAuthProperties;
import org.example.mdlp.auth.crypto.CodeSigner;
import org.example.mdlp.auth.model.AuthCodeRequest;
import org.example.mdlp.auth.model.AuthCodeResponse;
import org.example.mdlp.auth.model.AuthType;
import org.example.mdlp.auth.model.MdlpAuthException;
import org.example.mdlp.auth.model.SessionToken;
import org.example.mdlp.auth.model.TokenRequest;
import org.example.mdlp.auth.model.TokenResponse;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

@Service
public class MdlpAuthorizationService {
    private final MdlpAuthProperties properties;
    private final MdlpAuthClient authClient;
    private final CodeSigner codeSigner;
    private final Clock clock;

    public MdlpAuthorizationService(
            MdlpAuthProperties properties,
            MdlpAuthClient authClient,
            CodeSigner codeSigner,
            Clock clock
    ) {
        this.properties = properties;
        this.authClient = authClient;
        this.codeSigner = codeSigner;
        this.clock = clock;
    }

    public SessionToken authorize() {
        AuthCodeResponse codeResponse = authClient.requestAuthCode(new AuthCodeRequest(
                properties.getClientId(),
                properties.getClientSecret(),
                properties.getUserId(),
                properties.getAuthType()
        ));

        TokenRequest tokenRequest = createTokenRequest(codeResponse.getCode(), properties.getAuthType());
        TokenResponse tokenResponse = authClient.requestToken(tokenRequest);

        return new SessionToken(
                tokenResponse.getToken(),
                tokenResponse.getLifeTime(),
                Instant.now(clock)
        );
    }

    public void logout(SessionToken sessionToken) {
        if (sessionToken == null) {
            throw new MdlpAuthException("Session token is required for logout");
        }
        logout(sessionToken.getValue());
    }

    public void logout(String token) {
        requireNotBlank(token, "Session token is required for logout");
        authClient.logout(token.trim());
    }

    private TokenRequest createTokenRequest(String code, AuthType authType) {
        if (authType == AuthType.PASSWORD) {
            requireNotBlank(properties.getPassword(), "password is required for PASSWORD auth_type");
            return TokenRequest.withPassword(code, properties.getPassword());
        }
        if (authType == AuthType.SIGNED_CODE) {
            String signature = codeSigner.signDetachedBase64(code);
            return TokenRequest.withSignature(code, signature);
        }
        throw new MdlpAuthException("Unsupported auth_type: " + authType);
    }

    private void requireNotBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new MdlpAuthException(message);
        }
    }
}
