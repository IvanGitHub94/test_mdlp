package org.example.mdlp.auth.web;

import org.example.mdlp.auth.model.SessionToken;
import org.example.mdlp.auth.service.MdlpAuthorizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/demo/mdlp/auth")
public class AuthController {
    private final MdlpAuthorizationService authorizationService;

    public AuthController(MdlpAuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }

    @PostMapping("/token")
    public SessionTokenResponse token() {
        SessionToken sessionToken = authorizationService.authorize();
        return new SessionTokenResponse(sessionToken);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        SessionToken sessionToken = authorizationService.authorize();
        authorizationService.logout(sessionToken);
        return ResponseEntity.noContent().build();
    }
}
