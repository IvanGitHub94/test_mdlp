package org.example.mdlp.auth.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TokenResponse {
    private final String token;

    @JsonProperty("life_time")
    private final long lifeTime;

    @JsonCreator
    public TokenResponse(
            @JsonProperty("token") String token,
            @JsonProperty("life_time") long lifeTime
    ) {
        this.token = token;
        this.lifeTime = lifeTime;
    }

    public String getToken() {
        return token;
    }

    public long getLifeTime() {
        return lifeTime;
    }
}
