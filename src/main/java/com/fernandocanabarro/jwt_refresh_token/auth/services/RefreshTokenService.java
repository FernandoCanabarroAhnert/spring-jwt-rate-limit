package com.fernandocanabarro.jwt_refresh_token.auth.services;

import org.springframework.security.oauth2.jwt.Jwt;

public interface RefreshTokenService {
    abstract void saveRefreshToken(Jwt refreshToken);
    abstract void deleteRefreshToken(String refreshTokenJti);
    abstract boolean refreshTokenExists(String refreshTokenJti);
}
