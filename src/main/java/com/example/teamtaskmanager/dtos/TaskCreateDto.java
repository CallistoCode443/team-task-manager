package com.example.teamtaskmanager.dtos;

import java.time.Instant;

import com.example.teamtaskmanager.enums.TaskPriority;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TaskCreateDto {
    @NotBlank
    private String title;
    private String description;
    private Long assignedToId;
    @NotNull
    private TaskPriority priority;
    private Instant dueDate;
    @NotNull
    private Long teamId;
}
