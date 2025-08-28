package com.fernandocanabarro.jwt_refresh_token.shared.exceptions;

public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }

}
