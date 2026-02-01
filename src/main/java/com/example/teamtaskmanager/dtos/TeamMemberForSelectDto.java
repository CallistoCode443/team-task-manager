package com.example.teamtaskmanager.dtos;

import com.example.teamtaskmanager.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TeamMemberForSelectDto {
    private Long userId;
    private String username;
    private Role role;
}
