package com.example.teamtaskmanager.dtos;

import java.time.Instant;

import com.example.teamtaskmanager.enums.Role;

import lombok.Data;

@Data
public class TeamMemberResponseDto {
    private Long id;
    private Long teamId;
    private String teamName;
    private Role role;
    private Instant joinedAt;

    public TeamMemberResponseDto(Long id, Long teamId, String teamName, Role role, Instant joinedAt) {
        this.id = id;
        this.teamId = teamId;
        this.teamName = teamName;
        this.role = role;
        this.joinedAt = joinedAt;
    } 
}
