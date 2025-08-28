package com.fernandocanabarro.jwt_refresh_token.auth.services;

import org.springframework.security.oauth2.jwt.Jwt;

public interface BlacklistTokenService {
    abstract void addToBlacklist(Jwt accessToken);
    abstract boolean isTokenBlacklisted(String accessTokenJti);
}
