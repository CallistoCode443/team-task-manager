package com.example.teamtaskmanager.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.teamtaskmanager.dtos.JwtResponseDto;
import com.example.teamtaskmanager.dtos.LoginRequestDto;
import com.example.teamtaskmanager.dtos.RegisterRequestDto;
import com.example.teamtaskmanager.exceptions.ApiException;
import com.example.teamtaskmanager.services.AuthService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequestDto dto,
            HttpServletResponse response) {
        JwtResponseDto tokens = authService.register(dto);

        setRefreshTokenCookie(response, tokens.getRefreshToken());

        return ResponseEntity.ok(Map.of("accessToken", tokens.getAccessToken()));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequestDto dto,
            HttpServletResponse response) {
        JwtResponseDto tokens = authService.login(dto);

        setRefreshTokenCookie(response, tokens.getRefreshToken());

        return ResponseEntity.ok(Map.of("accessToken", tokens.getAccessToken()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refresh(
            @CookieValue(value = "refreshToken", required = false) String rawToken,
            HttpServletResponse response) {

        if (rawToken == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Отсутствует RefreshToken");
        }

        JwtResponseDto tokens = authService.refresh(rawToken);

        setRefreshTokenCookie(response, tokens.getRefreshToken());

        return ResponseEntity.ok(Map.of("accessToken", tokens.getAccessToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(value = "refreshToken", required = false) String rawToken,
            HttpServletResponse response) {

        if (rawToken != null) {
            authService.logout(rawToken);
        }

        clearRefreshTokenCookie(response);

        return ResponseEntity.noContent().build();
    }

    private void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        Cookie cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/api/auth");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(cookie);
    }

    private void clearRefreshTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("refreshToken", null);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/api/auth");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}
