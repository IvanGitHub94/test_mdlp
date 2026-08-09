package org.example.mdlp.auth.client;

import org.example.mdlp.auth.config.MdlpAuthProperties;
import org.example.mdlp.auth.model.AuthCodeRequest;
import org.example.mdlp.auth.model.AuthType;
import org.example.mdlp.auth.model.MdlpEnvironment;
import org.example.mdlp.auth.model.TokenRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class HttpMdlpAuthClientTest {
    @Test
    void sendsAuthRequestToConfiguredSandboxEndpoint() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        HttpMdlpAuthClient client = new HttpMdlpAuthClient(restTemplate, properties());

        server.expect(once(), requestTo("https://api.sb.mdlp.crpt.ru/api/v1/auth"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{"
                        + "\"client_id\":\"client\","
                        + "\"client_secret\":\"secret\","
                        + "\"user_id\":\"user\","
                        + "\"auth_type\":\"PASSWORD\""
                        + "}"))
                .andRespond(withSuccess("{\"code\":\"auth-code\"}", MediaType.APPLICATION_JSON));

        assertThat(client.requestAuthCode(new AuthCodeRequest("client", "secret", "user", AuthType.PASSWORD)).getCode())
                .isEqualTo("auth-code");
        server.verify();
    }

    @Test
    void sendsTokenRequestToConfiguredSandboxEndpoint() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        HttpMdlpAuthClient client = new HttpMdlpAuthClient(restTemplate, properties());

        server.expect(once(), requestTo("https://api.sb.mdlp.crpt.ru/api/v1/token"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"code\":\"auth-code\",\"password\":\"password123\"}"))
                .andRespond(withSuccess("{\"token\":\"real-token\",\"life_time\":30}", MediaType.APPLICATION_JSON));

        assertThat(client.requestToken(TokenRequest.withPassword("auth-code", "password123")).getToken())
                .isEqualTo("real-token");
        server.verify();
    }

    @Test
    void sendsLogoutWithMdlpAuthorizationHeader() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        HttpMdlpAuthClient client = new HttpMdlpAuthClient(restTemplate, properties());

        server.expect(once(), requestTo("https://api.sb.mdlp.crpt.ru/api/v1/auth/logout"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "token real-token"))
                .andRespond(withNoContent());

        client.logout("real-token");
        server.verify();
    }

    private MdlpAuthProperties properties() {
        MdlpAuthProperties properties = new MdlpAuthProperties();
        properties.setEnvironment(MdlpEnvironment.SANDBOX);
        properties.setBaseUrl("https://api.sb.mdlp.crpt.ru");
        properties.setVersion("api/v1");
        properties.setClientId("client");
        properties.setClientSecret("secret");
        properties.setUserId("user");
        properties.setAuthType(AuthType.PASSWORD);
        properties.setPassword("password123");
        properties.setClientMode("http");
        properties.setSignerMode("fake");
        return properties;
    }
}
