package org.example.mdlp.auth.web;

import org.example.mdlp.auth.model.MdlpAuthException;
import org.example.mdlp.auth.model.SessionToken;
import org.example.mdlp.auth.service.MdlpAuthorizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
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
    public ResponseEntity<Void> logout(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        authorizationService.logout(extractToken(authorizationHeader));
        return ResponseEntity.noContent().build();
    }

    private String extractToken(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.trim().isEmpty()) {
            throw new MdlpAuthException("Authorization header is required for logout");
        }

        String value = authorizationHeader.trim();
        String prefix = "token ";
        if (value.length() <= prefix.length() || !value.regionMatches(true, 0, prefix, 0, prefix.length())) {
            throw new MdlpAuthException("Authorization header must have format: token <token>");
        }

        String token = value.substring(prefix.length()).trim();
        if (token.isEmpty()) {
            throw new MdlpAuthException("Session token is required for logout");
        }
        return token;
    }
}
