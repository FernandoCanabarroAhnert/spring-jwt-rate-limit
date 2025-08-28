package com.fernandocanabarro.jwt_refresh_token.shared.exceptions;

public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }

}
