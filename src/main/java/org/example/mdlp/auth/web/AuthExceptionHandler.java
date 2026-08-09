package org.example.mdlp.auth.web;

import org.example.mdlp.auth.model.MdlpAuthException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class AuthExceptionHandler {
    @ExceptionHandler(MdlpAuthException.class)
    public ResponseEntity<Map<String, String>> handleMdlpAuthException(MdlpAuthException exception) {
        Map<String, String> body = new HashMap<>();
        body.put("error_code", "api.authentication.error");
        body.put("error_description", exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
