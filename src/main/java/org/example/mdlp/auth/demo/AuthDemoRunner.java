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
@ConditionalOnProperty(prefix = "mdlp.demo", name = "enabled", havingValue = "true")
public class AuthDemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AuthDemoRunner.class);

    private final MdlpAuthorizationService authorizationService;
    private final MdlpAuthProperties properties;

    public AuthDemoRunner(MdlpAuthorizationService authorizationService, MdlpAuthProperties properties) {
        this.authorizationService = authorizationService;
        this.properties = properties;
    }

    @Override
    public void run(String... args) {
        SessionToken sessionToken = authorizationService.authorize();

        log.info("MDLP auth endpoint: {}", properties.authUrl());
        log.info("MDLP token endpoint: {}", properties.tokenUrl());
        log.info("MDLP logout endpoint: {}", properties.logoutUrl());
        log.info("Received session token: {}", sessionToken.getToken());
        log.info("Token life_time: {} minutes", sessionToken.getLifeTimeMinutes());
        log.info("Use for protected calls: Authorization: {}", sessionToken.toAuthorizationHeader());

        authorizationService.logout(sessionToken);
        log.info("Session closed via logout");
    }
}
