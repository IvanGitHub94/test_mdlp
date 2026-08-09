package org.example.mdlp.auth.config;

import org.example.mdlp.auth.model.MdlpEnvironment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.profiles.active=prod",
        "mdlp.demo.enabled=false"
})
class ProdMdlpAuthPropertiesTest {
    @Autowired
    private MdlpAuthProperties properties;

    @Test
    void switchesToProductionEnvironmentByProfile() {
        assertThat(properties.getEnvironment()).isEqualTo(MdlpEnvironment.PROD);
        assertThat(properties.getBaseUrl()).isEqualTo("https://api.mdlp.crpt.ru");
        assertThat(properties.authEndpoint()).isEqualTo("https://api.mdlp.crpt.ru/api/v1/auth");
        assertThat(properties.tokenEndpoint()).isEqualTo("https://api.mdlp.crpt.ru/api/v1/token");
    }
}
