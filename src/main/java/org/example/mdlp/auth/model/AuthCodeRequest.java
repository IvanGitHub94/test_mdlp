package org.example.mdlp.auth.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AuthCodeRequest {
    @JsonProperty("client_id")
    private final String clientId;

    @JsonProperty("client_secret")
    private final String clientSecret;

    @JsonProperty("user_id")
    private final String userId;

    @JsonProperty("auth_type")
    private final AuthType authType;

    public AuthCodeRequest(String clientId, String clientSecret, String userId, AuthType authType) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.userId = userId;
        this.authType = authType;
    }

    public String getClientId() {
        return clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public String getUserId() {
        return userId;
    }

    public AuthType getAuthType() {
        return authType;
    }
}
