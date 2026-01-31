package com.example.teamtaskmanager.dtos;

import lombok.Data;

@Data
public class CreateInviteDto {
    private Integer maxUses;
    private Integer expiresInHours;
}
