package com.example.teamtaskmanager.services;

import java.util.Objects;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.teamtaskmanager.entities.User;
import com.example.teamtaskmanager.exceptions.ApiException;
import com.example.teamtaskmanager.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User getById(Long userId) {
        Objects.requireNonNull(userId, "userId cannot be null");

        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "пользователь с таким id найден"));
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "пользователь с таким email не найден"));
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional
    public User createNewUser(String username, String email, String password) {
        if (existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "пользователь с таким email уже существует");
        }

        User user = new User(username, email, passwordEncoder.encode(password));
        return userRepository.save(user);
    }
}
