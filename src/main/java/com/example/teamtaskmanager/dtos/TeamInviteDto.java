package com.example.teamtaskmanager.dtos;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TeamInviteDto {
    private Long id;
    private String token;
    private String fullUrl;
    private Instant expiresAt;
    private Integer maxUses;
    private Integer currentUses;
    private boolean revoked;
}
