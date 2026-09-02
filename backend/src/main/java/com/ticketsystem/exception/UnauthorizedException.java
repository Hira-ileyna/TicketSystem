package com.ticketsystem.exception;

/** EN: Thrown for authentication/authorization failures not covered by Spring Security itself. / TR: Spring Security tarafından kapsanmayan kimlik doğrulama/yetki hatalarında fırlatılır. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
