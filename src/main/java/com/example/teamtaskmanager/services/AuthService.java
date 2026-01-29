package com.example.teamtaskmanager.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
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
    private final TeamService teamService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;

    public JwtResponseDto register(RegisterRequestDto dto) {
        User user = userService.createNewUser(dto.getUsername(), dto.getEmail(), dto.getPassword());

        List<String> authorities = teamService.getUserAuthorities(user.getId());

        String accessToken = tokenProvider.generateAccessToken(user, authorities);
        String refreshToken = refreshTokenService.createRefreshToken(user);

        return new JwtResponseDto(accessToken, refreshToken);
    }

    public JwtResponseDto login(LoginRequestDto dto) {
        Authentication authenication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword()));

        User user = userService.getByEmail(dto.getEmail());

        List<String> authorities = authenication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        String accessToken = tokenProvider.generateAccessToken(user, authorities);
        String refreshToken = refreshTokenService.createRefreshToken(user);

        return new JwtResponseDto(accessToken, refreshToken);
    }

    public JwtResponseDto refresh(String rawRefreshToken) {
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(rawRefreshToken);
        User user = refreshToken.getUser();

        List<String> authorities = teamService.getUserAuthorities(user.getId());
        String newAccessToken = tokenProvider.generateAccessToken(user, authorities);

        return new JwtResponseDto(newAccessToken, rawRefreshToken);
    }

    public void logout(String rawRefreshToken) {
        refreshTokenService.revokeToken(rawRefreshToken);
    }
}
