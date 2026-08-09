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
        AuthCodeRequest authCodeRequest = new AuthCodeRequest(
                properties.getClientId(),
                properties.getClientSecret(),
                properties.getUserId(),
                properties.getAuthType()
        );
        AuthCodeResponse authCodeResponse = authClient.requestAuthCode(authCodeRequest);
        if (authCodeResponse == null || authCodeResponse.getCode() == null || authCodeResponse.getCode().isBlank()) {
            throw new MdlpAuthException("Auth code response is empty");
        }

        TokenRequest tokenRequest = buildTokenRequest(authCodeResponse.getCode());
        TokenResponse tokenResponse = authClient.requestToken(tokenRequest);
        if (tokenResponse == null || tokenResponse.getToken() == null || tokenResponse.getToken().isBlank()) {
            throw new MdlpAuthException("Token response is empty");
        }

        return new SessionToken(tokenResponse.getToken(), tokenResponse.getLifeTime(), clock.instant());
    }

    public void logout(SessionToken sessionToken) {
        if (sessionToken == null) {
            throw new MdlpAuthException("Session token is required for logout");
        }
        logout(sessionToken.getToken());
    }

    public void logout(String token) {
        if (token == null || token.isBlank()) {
            throw new MdlpAuthException("Session token is required for logout");
        }
        authClient.logout(token.trim());
    }

    private TokenRequest buildTokenRequest(String code) {
        if (properties.getAuthType() == AuthType.PASSWORD) {
            if (properties.getPassword() == null || properties.getPassword().isBlank()) {
                throw new MdlpAuthException("Password is required for PASSWORD auth type");
            }
            return TokenRequest.withPassword(code, properties.getPassword());
        }
        return TokenRequest.withSignature(code, codeSigner.sign(code));
    }
}
