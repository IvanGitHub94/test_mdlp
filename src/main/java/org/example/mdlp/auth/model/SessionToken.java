package org.example.mdlp.auth.model;

import java.time.Clock;
import java.time.Instant;

public class SessionToken {
    private final String token;
    private final int lifeTimeMinutes;
    private final Instant issuedAt;
    private final Instant expiresAt;

    public SessionToken(String token, int lifeTimeMinutes, Instant issuedAt) {
        this.token = token;
        this.lifeTimeMinutes = lifeTimeMinutes;
        this.issuedAt = issuedAt;
        this.expiresAt = issuedAt.plusSeconds(lifeTimeMinutes * 60L);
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

    public boolean isExpired(Clock clock) {
        return !clock.instant().isBefore(expiresAt);
    }

    public String toAuthorizationHeader() {
        return "token " + token;
    }
}
