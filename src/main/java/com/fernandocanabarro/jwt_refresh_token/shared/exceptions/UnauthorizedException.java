package com.fernandocanabarro.jwt_refresh_token.shared.exceptions;

public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

}
