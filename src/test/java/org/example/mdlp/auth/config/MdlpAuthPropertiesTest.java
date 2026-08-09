package org.example.mdlp.auth.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "mdlp.demo.enabled=false")
class MdlpAuthPropertiesTest {
    @Autowired
    private MdlpAuthProperties properties;

    @Test
    void loadsSandboxEndpoints() {
        assertEquals("https://api.sb.mdlp.crpt.ru", properties.getBaseUrl());
        assertEquals("https://api.sb.mdlp.crpt.ru/api/v1/auth", properties.authUrl());
        assertEquals("https://api.sb.mdlp.crpt.ru/api/v1/token", properties.tokenUrl());
        assertEquals("https://api.sb.mdlp.crpt.ru/api/v1/auth/logout", properties.logoutUrl());
    }
}
