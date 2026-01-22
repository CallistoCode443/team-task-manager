package com.example.teamtaskmanager.services;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.teamtaskmanager.entities.RefreshToken;
import com.example.teamtaskmanager.entities.User;
import com.example.teamtaskmanager.exceptions.ApiException;
import com.example.teamtaskmanager.repositories.RefreshTokenRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-token-duration}")
    private Duration refreshTokenDuration;

    @Transactional
    public String createRefreshToken(User user) {
        String rawToken = generateRefreshToken();
        Instant now = Instant.now();

        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setToken(rawToken);
        token.setCreatedAt(now);
        token.setExpiresAt(now.plus(refreshTokenDuration));
        token.setRevoked(false);
        refreshTokenRepository.save(token);

        return rawToken;
    }

    @Transactional
    public RefreshToken verifyRefreshToken(String rawToken) {
        RefreshToken token = findByToken(rawToken);

        if (token.isRevoked()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "RefreshToken аннулирован");
        }

        if (token.getExpiresAt().isBefore(Instant.now())) {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
            throw new ApiException(HttpStatus.BAD_REQUEST, "RefreshToken истёк");
        }

        return token;
    }

    @Transactional
    public void revokeToken(String rawToken) {
        RefreshToken token = findByToken(rawToken);

        token.setRevoked(true);
        refreshTokenRepository.save(token);
    }

    @Transactional(readOnly = true)
    public RefreshToken findByToken(String rawToken) {
        return refreshTokenRepository.findByToken(rawToken)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "RefreshToken не найден"));
    }

    private String generateRefreshToken() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        String token;

        do {
            random.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        } while (refreshTokenRepository.existsByToken(token));

        return token;
    }
}
