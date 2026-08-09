package org.example.mdlp.auth.model;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class SessionToken {
    private final String value;
    private final long lifeTimeMinutes;
    private final Instant issuedAt;
    private final Instant expiresAt;

    public SessionToken(String value, long lifeTimeMinutes, Instant issuedAt) {
        this.value = value;
        this.lifeTimeMinutes = lifeTimeMinutes;
        this.issuedAt = issuedAt;
        this.expiresAt = issuedAt.plus(lifeTimeMinutes, ChronoUnit.MINUTES);
    }

    public boolean isExpired(Clock clock) {
        return !Instant.now(clock).isBefore(expiresAt);
    }

    public String asAuthorizationHeader() {
        return "Authorization: token " + value;
    }

    public String getValue() {
        return value;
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
}
