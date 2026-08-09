package org.example.mdlp.auth.client;

import org.example.mdlp.auth.config.MdlpAuthProperties;
import org.example.mdlp.auth.model.AuthCodeRequest;
import org.example.mdlp.auth.model.AuthCodeResponse;
import org.example.mdlp.auth.model.MdlpAuthException;
import org.example.mdlp.auth.model.TokenRequest;
import org.example.mdlp.auth.model.TokenResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Component
@ConditionalOnProperty(prefix = "mdlp.api", name = "client-mode", havingValue = "http")
public class HttpMdlpAuthClient implements MdlpAuthClient {
    private final RestTemplate restTemplate;
    private final MdlpAuthProperties properties;

    public HttpMdlpAuthClient(RestTemplate restTemplate, MdlpAuthProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    @Override
    public AuthCodeResponse requestAuthCode(AuthCodeRequest request) {
        ResponseEntity<AuthCodeResponse> response = restTemplate.exchange(
                properties.authEndpoint(),
                HttpMethod.POST,
                new HttpEntity<>(request, jsonHeaders()),
                AuthCodeResponse.class
        );
        return requireBody(response.getBody(), "MDLP /auth response body is empty");
    }

    @Override
    public TokenResponse requestToken(TokenRequest request) {
        ResponseEntity<TokenResponse> response = restTemplate.exchange(
                properties.tokenEndpoint(),
                HttpMethod.POST,
                new HttpEntity<>(request, jsonHeaders()),
                TokenResponse.class
        );
        return requireBody(response.getBody(), "MDLP /token response body is empty");
    }

    @Override
    public void logout(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, "token " + token);
        restTemplate.exchange(
                properties.logoutEndpoint(),
                HttpMethod.GET,
                new HttpEntity<>(headers),
                Void.class
        );
    }

    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    private <T> T requireBody(T body, String message) {
        if (body == null) {
            throw new MdlpAuthException(message);
        }
        return body;
    }
}
