package com.example.teamtaskmanager.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.teamtaskmanager.entities.User;
import com.example.teamtaskmanager.security.CustomUserDetails;
import com.example.teamtaskmanager.services.UserService;

import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> me(@AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userService.getById(userDetails.getId());
        
        Map<String, String> response = new HashMap<>();

        response.put("username", user.getUsername());

        return ResponseEntity.ok(response);
    }
}
