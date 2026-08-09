package org.example.mdlp.auth.client;

import org.example.mdlp.auth.model.AuthCodeRequest;
import org.example.mdlp.auth.model.AuthCodeResponse;
import org.example.mdlp.auth.model.TokenRequest;
import org.example.mdlp.auth.model.TokenResponse;

public interface MdlpAuthClient {
    AuthCodeResponse requestAuthCode(AuthCodeRequest request);

    TokenResponse requestToken(TokenRequest request);

    void logout(String token);
}
