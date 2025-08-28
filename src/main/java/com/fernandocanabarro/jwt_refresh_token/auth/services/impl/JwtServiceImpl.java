package com.fernandocanabarro.jwt_refresh_token.auth.services.impl;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fernandocanabarro.jwt_refresh_token.auth.services.JwtService;
import com.fernandocanabarro.jwt_refresh_token.shared.exceptions.UnauthorizedException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;

    @Value("${jwt.access-token.duration}")
    private int accessTokenDuration;
    @Value("${jwt.refresh-token.duration}")
    private int refreshTokenDuration;

    @Override
    @Transactional
    public Jwt encodeAccessToken(Authentication authentication) {
        String accessTokenJti = UUID.randomUUID().toString();
        JwtClaimsSet accessTokenClaims = JwtClaimsSet.builder()
                .issuer("login-auth-api")
                .subject(authentication.getName())
                .id(accessTokenJti)
                .claim("username", authentication.getName())
                .claim("authorities",
                        authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plus(Duration.ofDays(accessTokenDuration)))
                .build();
        return this.jwtEncoder.encode(JwtEncoderParameters.from(accessTokenClaims));
    }

    @Override
    @Transactional
    public Jwt encodeRefreshToken(Authentication authentication) {
        String refreshTokenJti = UUID.randomUUID().toString();
        JwtClaimsSet refreshTokenClaims = JwtClaimsSet.builder()
                .issuer("login-auth-api")
                .subject(authentication.getName())
                .id(refreshTokenJti)
                .claim("username", authentication.getName())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plus(Duration.ofDays(refreshTokenDuration)))
                .build();
        return this.jwtEncoder.encode(JwtEncoderParameters.from(refreshTokenClaims));
    }

    @Override
    public Jwt decodeJwt(String token) {
        try {
            return this.jwtDecoder.decode(token);
        }
        catch (Exception e) {
            throw new UnauthorizedException("Invalid JWT token");
        }
    }

}
