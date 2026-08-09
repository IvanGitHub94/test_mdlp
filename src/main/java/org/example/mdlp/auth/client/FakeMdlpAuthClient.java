package org.example.mdlp.auth.client;

import org.example.mdlp.auth.config.MdlpAuthProperties;
import org.example.mdlp.auth.model.AuthCodeRequest;
import org.example.mdlp.auth.model.AuthCodeResponse;
import org.example.mdlp.auth.model.AuthType;
import org.example.mdlp.auth.model.MdlpAuthException;
import org.example.mdlp.auth.model.TokenRequest;
import org.example.mdlp.auth.model.TokenResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "mdlp.api", name = "client-mode", havingValue = "fake", matchIfMissing = true)
public class FakeMdlpAuthClient implements MdlpAuthClient {
    private static final Logger log = LoggerFactory.getLogger(FakeMdlpAuthClient.class);

    private static final String PASSWORD_CODE = "acf5c2c8-6d2c-41e5-ae75-6f98d3123d36";
    private static final String SIGNED_CODE = "d41c2054-8c95-4367-adec-41d16d20888c";
    private static final String PASSWORD_TOKEN = "64193f26-8564-49c1-b1f4-4d84880ebaa7";
    private static final String SIGNED_TOKEN = "cb33fd3a-1104-48de-88b2-1a64434f1eb5";
    private static final long LIFE_TIME_MINUTES = 30;

    private final MdlpAuthProperties properties;

    public FakeMdlpAuthClient(MdlpAuthProperties properties) {
        this.properties = properties;
    }

    @Override
    public AuthCodeResponse requestAuthCode(AuthCodeRequest request) {
        log.info("FAKE POST {} for userId={} authType={}", properties.authEndpoint(), request.getUserId(), request.getAuthType());
        requireNotBlank(request.getClientId(), "client_id is required");
        requireNotBlank(request.getClientSecret(), "client_secret is required");
        requireNotBlank(request.getUserId(), "user_id is required");

        if (request.getAuthType() == AuthType.PASSWORD) {
            return new AuthCodeResponse(PASSWORD_CODE);
        }
        if (request.getAuthType() == AuthType.SIGNED_CODE) {
            return new AuthCodeResponse(SIGNED_CODE);
        }
        throw new MdlpAuthException("Unsupported auth_type: " + request.getAuthType());
    }

    @Override
    public TokenResponse requestToken(TokenRequest request) {
        log.info("FAKE POST {} for code={}", properties.tokenEndpoint(), request.getCode());
        if (PASSWORD_CODE.equals(request.getCode())) {
            requireNotBlank(request.getPassword(), "password is required for PASSWORD auth_type");
            return new TokenResponse(PASSWORD_TOKEN, LIFE_TIME_MINUTES);
        }
        if (SIGNED_CODE.equals(request.getCode())) {
            requireNotBlank(request.getSignature(), "signature is required for SIGNED_CODE auth_type");
            return new TokenResponse(SIGNED_TOKEN, LIFE_TIME_MINUTES);
        }
        throw new MdlpAuthException("Unknown authentication code: " + request.getCode());
    }

    @Override
    public void logout(String token) {
        requireNotBlank(token, "token is required for logout");
        log.info("FAKE GET {} with Authorization: token {}", properties.logoutEndpoint(), token);
    }

    private void requireNotBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new MdlpAuthException(message);
        }
    }
}
