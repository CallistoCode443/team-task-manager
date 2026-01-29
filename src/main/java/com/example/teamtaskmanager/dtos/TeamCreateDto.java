package com.example.teamtaskmanager.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TeamCreateDto {
    @NotBlank
    private String name;
}