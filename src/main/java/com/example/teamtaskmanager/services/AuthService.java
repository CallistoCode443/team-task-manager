package com.example.teamtaskmanager.services;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import com.example.teamtaskmanager.dtos.JwtResponseDto;
import com.example.teamtaskmanager.dtos.LoginRequestDto;
import com.example.teamtaskmanager.dtos.RegisterRequestDto;
import com.example.teamtaskmanager.entities.RefreshToken;
import com.example.teamtaskmanager.entities.User;
import com.example.teamtaskmanager.security.JwtTokenProvider;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;

    public JwtResponseDto register(RegisterRequestDto dto) {
        User user = userService.createNewUser(dto.getUsername(), dto.getEmail(), dto.getPassword());

        String accessToken = tokenProvider.generateAccessToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);

        return new JwtResponseDto(accessToken, refreshToken);
    }

    public JwtResponseDto login(LoginRequestDto dto) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword()));

        User user = userService.getByEmail(dto.getEmail());

        String accessToken = tokenProvider.generateAccessToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);

        return new JwtResponseDto(accessToken, refreshToken);
    }

    public JwtResponseDto refresh(String rawRefreshToken) {
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(rawRefreshToken);
        User user = refreshToken.getUser();

        String newAccessToken = tokenProvider.generateAccessToken(user);

        return new JwtResponseDto(newAccessToken, rawRefreshToken);
    }

    public void logout(String rawRefreshToken) {
        refreshTokenService.revokeToken(rawRefreshToken);
    }
}
