package org.example.mdlp.auth.config;

import org.example.mdlp.auth.model.AuthType;
import org.example.mdlp.auth.model.MdlpEnvironment;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Validated
@ConfigurationProperties(prefix = "mdlp.api")
public class MdlpAuthProperties {
    @NotNull
    private MdlpEnvironment environment = MdlpEnvironment.SANDBOX;

    @NotBlank
    private String baseUrl;

    @NotBlank
    private String version = "api/v1";

    @NotBlank
    private String clientId;

    @NotBlank
    private String clientSecret;

    @NotBlank
    private String userId;

    @NotNull
    private AuthType authType = AuthType.PASSWORD;

    private String password;

    @NotBlank
    private String clientMode = "fake";

    @NotBlank
    private String signerMode = "fake";

    public String authEndpoint() {
        return endpoint("/auth");
    }

    public String tokenEndpoint() {
        return endpoint("/token");
    }

    public String logoutEndpoint() {
        return endpoint("/auth/logout");
    }

    private String endpoint(String path) {
        String normalizedBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String normalizedVersion = version.startsWith("/") ? version.substring(1) : version;
        return normalizedBaseUrl + "/" + normalizedVersion + path;
    }

    public MdlpEnvironment getEnvironment() {
        return environment;
    }

    public void setEnvironment(MdlpEnvironment environment) {
        this.environment = environment;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public AuthType getAuthType() {
        return authType;
    }

    public void setAuthType(AuthType authType) {
        this.authType = authType;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getClientMode() {
        return clientMode;
    }

    public void setClientMode(String clientMode) {
        this.clientMode = clientMode;
    }

    public String getSignerMode() {
        return signerMode;
    }

    public void setSignerMode(String signerMode) {
        this.signerMode = signerMode;
    }
}
