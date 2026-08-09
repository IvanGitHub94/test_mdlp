package org.example.mdlp.auth.config;

import org.example.mdlp.auth.model.MdlpEnvironment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "mdlp.demo.enabled=false")
class SandboxMdlpAuthPropertiesTest {
    @Autowired
    private MdlpAuthProperties properties;

    @Test
    void usesSandboxEnvironmentByDefault() {
        assertThat(properties.getEnvironment()).isEqualTo(MdlpEnvironment.SANDBOX);
        assertThat(properties.getBaseUrl()).isEqualTo("https://api.sb.mdlp.crpt.ru");
        assertThat(properties.authEndpoint()).isEqualTo("https://api.sb.mdlp.crpt.ru/api/v1/auth");
        assertThat(properties.tokenEndpoint()).isEqualTo("https://api.sb.mdlp.crpt.ru/api/v1/token");
    }
}
