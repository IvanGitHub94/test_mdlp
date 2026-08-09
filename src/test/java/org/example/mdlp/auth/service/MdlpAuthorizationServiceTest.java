package org.example.mdlp.auth.service;

import org.example.mdlp.auth.client.FakeMdlpAuthClient;
import org.example.mdlp.auth.config.MdlpAuthProperties;
import org.example.mdlp.auth.crypto.CodeSigner;
import org.example.mdlp.auth.crypto.FakeCodeSigner;
import org.example.mdlp.auth.model.AuthType;
import org.example.mdlp.auth.model.MdlpAuthException;
import org.example.mdlp.auth.model.MdlpEnvironment;
import org.example.mdlp.auth.model.SessionToken;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MdlpAuthorizationServiceTest {
    private static final Instant NOW = Instant.parse("2026-08-08T19:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @Test
    void authorizesWithPasswordUsingTwoStepFlow() {
        MdlpAuthProperties properties = defaultProperties(AuthType.PASSWORD);
        MdlpAuthorizationService service = service(properties, new FakeCodeSigner());

        SessionToken sessionToken = service.authorize();

        assertThat(sessionToken.getValue()).isEqualTo("64193f26-8564-49c1-b1f4-4d84880ebaa7");
        assertThat(sessionToken.getLifeTimeMinutes()).isEqualTo(30);
        assertThat(sessionToken.getIssuedAt()).isEqualTo(NOW);
        assertThat(sessionToken.asAuthorizationHeader())
                .isEqualTo("Authorization: token 64193f26-8564-49c1-b1f4-4d84880ebaa7");
    }

    @Test
    void authorizesWithSignedCodeUsingCodeSigner() {
        MdlpAuthProperties properties = defaultProperties(AuthType.SIGNED_CODE);
        RecordingCodeSigner signer = new RecordingCodeSigner();
        MdlpAuthorizationService service = service(properties, signer);

        SessionToken sessionToken = service.authorize();

        assertThat(signer.lastCode).isEqualTo("d41c2054-8c95-4367-adec-41d16d20888c");
        assertThat(sessionToken.getValue()).isEqualTo("cb33fd3a-1104-48de-88b2-1a64434f1eb5");
    }

    @Test
    void detectsExpiredTokenByLifeTime() {
        SessionToken sessionToken = new SessionToken("token", 30, NOW);

        assertThat(sessionToken.isExpired(Clock.fixed(NOW.plusSeconds(29 * 60), ZoneOffset.UTC))).isFalse();
        assertThat(sessionToken.isExpired(Clock.fixed(NOW.plusSeconds(30 * 60), ZoneOffset.UTC))).isTrue();
    }

    @Test
    void failsWhenPasswordAuthHasNoPassword() {
        MdlpAuthProperties properties = defaultProperties(AuthType.PASSWORD);
        properties.setPassword(" ");
        MdlpAuthorizationService service = service(properties, new FakeCodeSigner());

        assertThatThrownBy(service::authorize)
                .isInstanceOf(MdlpAuthException.class)
                .hasMessage("password is required for PASSWORD auth_type");
    }

    @Test
    void fakeSignerReturnsBase64Signature() {
        String signature = new FakeCodeSigner().signDetachedBase64("code");

        assertThat(Base64.getDecoder().decode(signature)).isNotEmpty();
    }

    private MdlpAuthorizationService service(MdlpAuthProperties properties, CodeSigner signer) {
        return new MdlpAuthorizationService(properties, new FakeMdlpAuthClient(properties), signer, FIXED_CLOCK);
    }

    private MdlpAuthProperties defaultProperties(AuthType authType) {
        MdlpAuthProperties properties = new MdlpAuthProperties();
        properties.setEnvironment(MdlpEnvironment.SANDBOX);
        properties.setBaseUrl("https://api.sb.mdlp.crpt.ru");
        properties.setVersion("api/v1");
        properties.setClientId("7df0d06f-6510-44fe-a378-76cb53e2605f");
        properties.setClientSecret("49781b3a-19d5-4ad7-b1b6-abb57e598d41");
        properties.setUserId(authType == AuthType.PASSWORD ? "user" : "1865725612");
        properties.setAuthType(authType);
        properties.setPassword("password123");
        properties.setClientMode("fake");
        properties.setSignerMode("fake");
        return properties;
    }

    private static class RecordingCodeSigner implements CodeSigner {
        private String lastCode;

        @Override
        public String signDetachedBase64(String code) {
            this.lastCode = code;
            return Base64.getEncoder().encodeToString(("signed:" + code).getBytes());
        }
    }
}
