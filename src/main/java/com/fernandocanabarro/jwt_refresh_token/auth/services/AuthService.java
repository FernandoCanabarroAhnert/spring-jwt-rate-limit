package com.fernandocanabarro.jwt_refresh_token.auth.services;

import com.fernandocanabarro.jwt_refresh_token.auth.dto.AuthRequestDto;
import com.fernandocanabarro.jwt_refresh_token.auth.dto.TokenResponseDto;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
    abstract void register(AuthRequestDto request);
    abstract TokenResponseDto login(AuthRequestDto request, HttpServletResponse response);
    abstract TokenResponseDto refreshToken(HttpServletRequest request);
    abstract void logout(HttpServletRequest request, HttpServletResponse response);
}
