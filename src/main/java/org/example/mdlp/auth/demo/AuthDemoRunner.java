package org.example.mdlp.auth.demo;

import org.example.mdlp.auth.config.MdlpAuthProperties;
import org.example.mdlp.auth.model.SessionToken;
import org.example.mdlp.auth.service.MdlpAuthorizationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "mdlp.demo", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AuthDemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AuthDemoRunner.class);

    private final MdlpAuthProperties properties;
    private final MdlpAuthorizationService authorizationService;

    public AuthDemoRunner(MdlpAuthProperties properties, MdlpAuthorizationService authorizationService) {
        this.properties = properties;
        this.authorizationService = authorizationService;
    }

    @Override
    public void run(String... args) {
        SessionToken sessionToken = authorizationService.authorize();
        log.info("MDLP environment: {}", properties.getEnvironment());
        log.info("MDLP auth endpoint: {}", properties.authEndpoint());
        log.info("MDLP token endpoint: {}", properties.tokenEndpoint());
        log.info("Received session token: {}", sessionToken.getValue());
        log.info("Token life_time: {} minutes", sessionToken.getLifeTimeMinutes());
        log.info("Use for protected calls: {}", sessionToken.asAuthorizationHeader());
    }
}
