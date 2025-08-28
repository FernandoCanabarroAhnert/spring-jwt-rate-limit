package com.fernandocanabarro.jwt_refresh_token.auth.services.impl;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import com.fernandocanabarro.jwt_refresh_token.auth.services.RefreshTokenService;
import com.fernandocanabarro.jwt_refresh_token.shared.constants.CacheKeys;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${jwt.refresh-token.duration}")
    private int refreshTokenDuration;
    
    @Override
    public void saveRefreshToken(Jwt refreshToken) {
        this.redisTemplate.opsForValue().set(CacheKeys.REFRESH_TOKEN_CACHE_KEY + ":" + refreshToken.getId(), refreshToken.getTokenValue(),
                Duration.ofDays(refreshTokenDuration));
    }

    @Override
    public void deleteRefreshToken(String refreshTokenJti) {
        this.redisTemplate.delete(CacheKeys.REFRESH_TOKEN_CACHE_KEY + ":" + refreshTokenJti);
    }

    @Override
    public boolean refreshTokenExists(String refreshTokenJti) {
        return this.redisTemplate.hasKey(CacheKeys.REFRESH_TOKEN_CACHE_KEY + ":" + refreshTokenJti);
    }

    

}
