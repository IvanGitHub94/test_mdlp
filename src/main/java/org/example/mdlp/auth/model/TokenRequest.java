package org.example.mdlp.auth.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TokenRequest {
    @JsonProperty("code")
    private final String code;

    @JsonProperty("password")
    private final String password;

    @JsonProperty("signature")
    private final String signature;

    private TokenRequest(String code, String password, String signature) {
        this.code = code;
        this.password = password;
        this.signature = signature;
    }

    public static TokenRequest withPassword(String code, String password) {
        return new TokenRequest(code, password, null);
    }

    public static TokenRequest withSignature(String code, String signature) {
        return new TokenRequest(code, null, signature);
    }

    public String getCode() {
        return code;
    }

    public String getPassword() {
        return password;
    }

    public String getSignature() {
        return signature;
    }
}
