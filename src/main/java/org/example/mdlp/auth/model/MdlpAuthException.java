package org.example.mdlp.auth.model;

public class MdlpAuthException extends RuntimeException {
    public MdlpAuthException(String message) {
        super(message);
    }

    public MdlpAuthException(String message, Throwable cause) {
        super(message, cause);
    }
}
