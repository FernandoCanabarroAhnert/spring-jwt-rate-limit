package com.fernandocanabarro.jwt_refresh_token.auth.services;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

public interface JwtService {
    abstract Jwt encodeAccessToken(Authentication authentication);
    abstract Jwt encodeRefreshToken(Authentication authentication);
    abstract Jwt decodeJwt(String token);
}
