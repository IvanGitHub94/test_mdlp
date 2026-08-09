package org.example.mdlp.auth.client;

import org.example.mdlp.auth.config.MdlpAuthProperties;
import org.example.mdlp.auth.model.AuthCodeRequest;
import org.example.mdlp.auth.model.AuthCodeResponse;
import org.example.mdlp.auth.model.AuthType;
import org.example.mdlp.auth.model.TokenRequest;
import org.example.mdlp.auth.model.TokenResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class FakeMdlpAuthClient implements MdlpAuthClient {
    private static final Logger log = LoggerFactory.getLogger(FakeMdlpAuthClient.class);

    private final MdlpAuthProperties properties;

    public FakeMdlpAuthClient(MdlpAuthProperties properties) {
        this.properties = properties;
    }

    @Override
    public AuthCodeResponse requestAuthCode(AuthCodeRequest request) {
        log.info("FAKE POST {} for userId={} authType={}",
                properties.authUrl(), request.getUserId(), request.getAuthType());
        String code = request.getAuthType() == AuthType.SIGNED_CODE
                ? "d41c2054-8c95-4367-adec-41d16d20888c"
                : "acf5c2c8-6d2c-41e5-ae75-6f98d3123d36";
        return new AuthCodeResponse(code);
    }

    @Override
    public TokenResponse requestToken(TokenRequest request) {
        log.info("FAKE POST {} for code={}", properties.tokenUrl(), request.getCode());
        return new TokenResponse("64193f26-8564-49c1-b1f4-4d84880ebaa9", 30);
    }

    @Override
    public void logout(String token) {
        // пишем "FAKE GET", так как у API МДЛП метод именно GET: /api/v1/auth/logout
        log.info("FAKE GET {} with Authorization: token {}", properties.logoutUrl(), token);
    }
}
