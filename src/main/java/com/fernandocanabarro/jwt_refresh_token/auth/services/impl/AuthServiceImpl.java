package com.fernandocanabarro.jwt_refresh_token.auth.services.impl;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fernandocanabarro.jwt_refresh_token.auth.dto.AuthRequestDto;
import com.fernandocanabarro.jwt_refresh_token.auth.dto.TokenResponseDto;
import com.fernandocanabarro.jwt_refresh_token.auth.entities.User;
import com.fernandocanabarro.jwt_refresh_token.auth.enums.RoleAuthority;
import com.fernandocanabarro.jwt_refresh_token.auth.repositories.RoleRepository;
import com.fernandocanabarro.jwt_refresh_token.auth.repositories.UserRepository;
import com.fernandocanabarro.jwt_refresh_token.auth.services.AuthService;
import com.fernandocanabarro.jwt_refresh_token.auth.services.BlacklistTokenService;
import com.fernandocanabarro.jwt_refresh_token.auth.services.JwtService;
import com.fernandocanabarro.jwt_refresh_token.auth.services.RefreshTokenService;
import com.fernandocanabarro.jwt_refresh_token.shared.exceptions.ConflictException;
import com.fernandocanabarro.jwt_refresh_token.shared.exceptions.UnauthorizedException;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final BlacklistTokenService blacklistTokenService;
    
    @Value("${jwt.refresh-token.duration}")
    private int refreshTokenDuration;
    @Value("${jwt.cookie.secure}")
    private boolean secureCookie;

    @Override
    @Transactional
    public void register(AuthRequestDto request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already registered");
        }
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(this.passwordEncoder.encode(request.getPassword()));
        user.addRole(roleRepository.findByAuthority(RoleAuthority.USER.getAuthority()));
        userRepository.save(user);
    }

    @Override
    public TokenResponseDto login(AuthRequestDto request, HttpServletResponse response) {
        Authentication authentication = new UsernamePasswordAuthenticationToken(request.getEmail(),request.getPassword());
        Authentication authenticationResponse = this.authenticationManager.authenticate(authentication);
        Jwt accessToken = this.jwtService.encodeAccessToken(authenticationResponse);
        Jwt refreshToken = this.jwtService.encodeRefreshToken(authenticationResponse);
        this.refreshTokenService.saveRefreshToken(refreshToken);
        this.setRefreshTokenOnCookie(response, refreshToken.getTokenValue());
        return new TokenResponseDto(accessToken.getTokenValue());
    }

    @Override
    @Transactional
    public TokenResponseDto refreshToken(HttpServletRequest request) {
        String refreshToken = this.obtainRefreshTokenFromCookie(request);
        Jwt decodedJwt = this.jwtService.decodeJwt(refreshToken);
        if (!refreshTokenService.refreshTokenExists(decodedJwt.getId())) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        String email = decodedJwt.getSubject();
        User user = this.userRepository.findByEmail(email)
            .orElseThrow(() -> new UnauthorizedException("User not found"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword(), user.getAuthorities());
        Jwt accessToken = this.jwtService.encodeAccessToken(authentication);
        return new TokenResponseDto(accessToken.getTokenValue());
    }

    @Override
    @Transactional
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = this.obtainRefreshTokenFromCookie(request);
        Jwt decodedJwt = this.jwtService.decodeJwt(refreshToken);
        this.refreshTokenService.deleteRefreshToken(decodedJwt.getId());
        this.setRefreshTokenOnCookie(response, "");
        String bearerToken = request.getHeader("Authorization"); 
        Jwt decodedAccessToken = this.jwtService.decodeJwt(bearerToken.split(" ")[1]); 
        this.blacklistTokenService.addToBlacklist(decodedAccessToken);
    }

    private void setRefreshTokenOnCookie(HttpServletResponse response, String refreshToken) {
        ResponseCookie cookie = ResponseCookie.from("refresh_token", refreshToken)
                .path("/")
                .maxAge(Duration.ofDays(refreshTokenDuration).minusHours(3L))
                .sameSite("None")
                .httpOnly(true)
                .secure(this.secureCookie)
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    private String obtainRefreshTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            throw new UnauthorizedException("No refresh cookie");
        }
        String refreshToken = null;
        for (Cookie c : cookies) {
            if ("refresh_token".equals(c.getName())) {
                refreshToken = c.getValue();
            }
        }
        if (refreshToken == null) {
            throw new UnauthorizedException("No refresh token");
        }
        return refreshToken;
    }

}
