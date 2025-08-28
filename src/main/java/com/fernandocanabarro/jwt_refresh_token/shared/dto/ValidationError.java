package com.fernandocanabarro.jwt_refresh_token.shared.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ValidationError extends StandardError {

    private List<FieldMessage> errors = new ArrayList<>();

    public ValidationError(Instant timestamp, Integer status, String error, String message, String path) {
        super(timestamp, status, error, message, path);
    }

    public ValidationError(Instant timestamp, Integer status, String error, String message, String path, List<FieldMessage> errors) {
        super(timestamp, status, error, message, path);
        this.errors = errors;
    }

    public void addError(String field, String message) {
        this.errors.add(new FieldMessage(field, message));
    }

    public List<FieldMessage> getErrors() {
        return errors;
    }

    public void setErrors(List<FieldMessage> errors) {
        this.errors = errors;
    }

}
