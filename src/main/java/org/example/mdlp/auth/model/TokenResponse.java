package org.example.mdlp.auth.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TokenResponse {
    private final String token;
    private final int lifeTime;

    @JsonCreator
    public TokenResponse(
            @JsonProperty("token") String token,
            @JsonProperty("life_time") int lifeTime
    ) {
        this.token = token;
        this.lifeTime = lifeTime;
    }

    public String getToken() {
        return token;
    }

    public int getLifeTime() {
        return lifeTime;
    }
}
