package com.fernandocanabarro.jwt_refresh_token.auth.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthRequestDto {

    @NotBlank(message = "Required field")
    private String email;
    @NotBlank(message = "Required field")
    private String password;
    
    public String getEmail() {
        return email;
    }
    public String getPassword() {
        return password;
    }

    

}
