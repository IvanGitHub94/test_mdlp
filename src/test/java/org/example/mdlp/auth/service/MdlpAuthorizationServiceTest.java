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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MdlpAuthorizationServiceTest {
    private MdlpAuthProperties properties;
    private RecordingAuthClient authClient;
    private RecordingCodeSigner codeSigner;
    private Clock clock;
    private MdlpAuthorizationService service;

    @BeforeEach
    void setUp() {
        properties = new MdlpAuthProperties();
        properties.setBaseUrl("https://api.sb.mdlp.crpt.ru");
        properties.setVersion("api/v1");
        properties.setClientId("client");
        properties.setClientSecret("secret");
        properties.setUserId("user");
        properties.setAuthType(AuthType.PASSWORD);
        properties.setPassword("password123");

        authClient = new RecordingAuthClient();
        codeSigner = new RecordingCodeSigner();
        clock = Clock.fixed(Instant.parse("2026-08-09T10:00:00Z"), ZoneOffset.UTC);
        service = new MdlpAuthorizationService(properties, authClient, codeSigner, clock);
    }

    @Test
    void authorizeWithPasswordReturnsSessionToken() {
        SessionToken token = service.authorize();

        assertEquals("fake-token", token.getToken());
        assertEquals(30, token.getLifeTimeMinutes());
        assertEquals(Instant.parse("2026-08-09T10:00:00Z"), token.getIssuedAt());
        assertEquals(Instant.parse("2026-08-09T10:30:00Z"), token.getExpiresAt());
        assertEquals("token fake-token", token.toAuthorizationHeader());
        assertFalse(token.isExpired(clock));
        assertEquals(1, authClient.authRequests.size());
        assertEquals(1, authClient.tokenRequests.size());
        assertEquals("password123", authClient.tokenRequests.get(0).getPassword());
        assertEquals(0, codeSigner.signedCodes.size());
    }

    @Test
    void authorizeWithSignedCodeUsesSigner() {
        properties.setAuthType(AuthType.SIGNED_CODE);
        properties.setPassword(null);

        SessionToken token = service.authorize();

        assertEquals("fake-token", token.getToken());
        assertEquals(1, codeSigner.signedCodes.size());
        assertEquals("auth-code", codeSigner.signedCodes.get(0));
        assertEquals("signed:auth-code", authClient.tokenRequests.get(0).getSignature());
    }

    @Test
    void authorizeFailsWithoutPasswordForPasswordAuth() {
        properties.setPassword(" ");

        assertThrows(MdlpAuthException.class, () -> service.authorize());
    }

    @Test
    void logoutCallsClientWithToken() {
        SessionToken token = service.authorize();

        service.logout(token);

        assertEquals(List.of("fake-token"), authClient.logoutTokens);
    }

    @Test
    void logoutFailsWithoutToken() {
        assertThrows(MdlpAuthException.class, () -> service.logout((SessionToken) null));
        assertThrows(MdlpAuthException.class, () -> service.logout(" "));
    }

    @Test
    void logoutByTokenStringCallsClient() {
        service.logout("existing-token");

        assertEquals(List.of("existing-token"), authClient.logoutTokens);
    }

    @Test
    void sessionTokenExpiresAfterLifeTime() {
        SessionToken token = service.authorize();
        Clock later = Clock.fixed(Instant.parse("2026-08-09T10:30:00Z"), ZoneOffset.UTC);

        assertTrue(token.isExpired(later));
    }

    private static class RecordingAuthClient implements MdlpAuthClient {
        private final List<AuthCodeRequest> authRequests = new ArrayList<>();
        private final List<TokenRequest> tokenRequests = new ArrayList<>();
        private final List<String> logoutTokens = new ArrayList<>();

        @Override
        public AuthCodeResponse requestAuthCode(AuthCodeRequest request) {
            authRequests.add(request);
            return new AuthCodeResponse("auth-code");
        }

        @Override
        public TokenResponse requestToken(TokenRequest request) {
            tokenRequests.add(request);
            return new TokenResponse("fake-token", 30);
        }

        @Override
        public void logout(String token) {
            logoutTokens.add(token);
        }
    }

    private static class RecordingCodeSigner implements CodeSigner {
        private final List<String> signedCodes = new ArrayList<>();

        @Override
        public String sign(String code) {
            signedCodes.add(code);
            return "signed:" + code;
        }
    }
}
