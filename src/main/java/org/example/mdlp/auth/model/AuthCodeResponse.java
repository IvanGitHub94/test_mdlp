package org.example.mdlp.auth.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class AuthCodeResponse {
    private final String code;

    @JsonCreator
    public AuthCodeResponse(@JsonProperty("code") String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
