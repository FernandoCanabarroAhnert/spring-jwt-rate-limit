package com.fernandocanabarro.jwt_refresh_token.auth.services.impl;

import java.time.Duration;
import java.time.Instant;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import com.fernandocanabarro.jwt_refresh_token.auth.services.BlacklistTokenService;
import com.fernandocanabarro.jwt_refresh_token.shared.constants.CacheKeys;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BlacklistTokenServiceImpl implements BlacklistTokenService {

    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public void addToBlacklist(Jwt accessToken) {
        String accessTokenJti = accessToken.getId();
        Duration accessTokenTimeLeft = Duration.between(Instant.now(), accessToken.getExpiresAt());
        this.redisTemplate.opsForValue().set(CacheKeys.BLACKLIST_JWT_CACHE_KEY + ":" + accessTokenJti, accessToken.getTokenValue(), accessTokenTimeLeft);
    }

    @Override
    public boolean isTokenBlacklisted(String accessTokenJti) {
        return this.redisTemplate.hasKey(CacheKeys.BLACKLIST_JWT_CACHE_KEY + ":" + accessTokenJti);
    }

}
