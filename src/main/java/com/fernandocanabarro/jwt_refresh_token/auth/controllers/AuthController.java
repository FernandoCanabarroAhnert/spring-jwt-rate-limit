package com.fernandocanabarro.jwt_refresh_token.auth.controllers;

import java.util.concurrent.TimeUnit;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fernandocanabarro.jwt_refresh_token.auth.dto.AuthRequestDto;
import com.fernandocanabarro.jwt_refresh_token.auth.dto.TokenResponseDto;
import com.fernandocanabarro.jwt_refresh_token.auth.services.AuthService;
import com.fernandocanabarro.jwt_refresh_token.shared.annotations.RateLimit;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @RateLimit(capacity = 15, refillTokens = 15, refillPeriod = 30, refillUnit = TimeUnit.SECONDS)
    public ResponseEntity<Void> register(@RequestBody @Valid AuthRequestDto request) {
        this.authService.register(request);
        return ResponseEntity.status(201).build();
    }

    @PostMapping("/login")
    @RateLimit(capacity = 5, refillTokens = 5, refillPeriod = 60, refillUnit = TimeUnit.SECONDS)
    public ResponseEntity<TokenResponseDto> login(@RequestBody @Valid AuthRequestDto request, HttpServletResponse response) {
        TokenResponseDto authResponse = this.authService.login(request, response);
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<TokenResponseDto> refreshToken(HttpServletRequest request) {
        TokenResponseDto tokenResponse = this.authService.refreshToken(request);
        return ResponseEntity.ok(tokenResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        this.authService.logout(request, response);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/secure")
    @PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_ADMIN')")
    public ResponseEntity<String> secureEndpoint() {
        return ResponseEntity.ok("This is a secure endpoint");
    }

}
