package org.example.mdlp.auth.web;

import org.example.mdlp.auth.model.SessionToken;

import java.time.Instant;

public class SessionTokenResponse {
    private final String token;
    private final long lifeTimeMinutes;
    private final Instant issuedAt;
    private final Instant expiresAt;
    private final String authorizationHeader;

    public SessionTokenResponse(SessionToken sessionToken) {
        this.token = sessionToken.getValue();
        this.lifeTimeMinutes = sessionToken.getLifeTimeMinutes();
        this.issuedAt = sessionToken.getIssuedAt();
        this.expiresAt = sessionToken.getExpiresAt();
        this.authorizationHeader = sessionToken.asAuthorizationHeader();
    }

    public String getToken() {
        return token;
    }

    public long getLifeTimeMinutes() {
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
