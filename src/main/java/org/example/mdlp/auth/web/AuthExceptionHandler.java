package org.example.mdlp.auth.web;

import org.example.mdlp.auth.model.MdlpAuthException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class AuthExceptionHandler {
    @ExceptionHandler(MdlpAuthException.class)
    public ResponseEntity<Map<String, String>> handleMdlpAuthException(MdlpAuthException exception) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "error_code", "api.authentication.error",
                        "error_description", exception.getMessage()
                ));
    }
}
