package org.example.mdlp.auth.web;

import org.example.mdlp.auth.model.SessionToken;

import java.time.Instant;

// для простого примера можно было бы и переиспользовать модель токена,
// но лучше все-таки разделить модель и DTO
public class SessionTokenResponse {
    private final String token;
    private final int lifeTimeMinutes;
    private final Instant issuedAt;
    private final Instant expiresAt;
    private final String authorizationHeader;

    public SessionTokenResponse(SessionToken sessionToken) {
        this.token = sessionToken.getToken();
        this.lifeTimeMinutes = sessionToken.getLifeTimeMinutes();
        this.issuedAt = sessionToken.getIssuedAt();
        this.expiresAt = sessionToken.getExpiresAt();
        this.authorizationHeader = "Authorization: " + sessionToken.toAuthorizationHeader();
    }

    public String getToken() {
        return token;
    }

    public int getLifeTimeMinutes() {
        return lifeTimeMinutes;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public String getAuthorizationHeader() {
        return authorizationHeader;
    }
}
