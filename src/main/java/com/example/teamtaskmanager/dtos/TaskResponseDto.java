package com.example.teamtaskmanager.dtos;

import java.time.Instant;

import com.example.teamtaskmanager.enums.TaskPriority;
import com.example.teamtaskmanager.enums.TaskStatus;

import lombok.Data;

@Data
public class TaskResponseDto {
    private Long taskId;
    private String title;
    private String description;
    private TaskPriority priority;
    private TaskStatus status;
    private Long teamId;
    private Instant dueDate;
    private Long createdById;
    private String createdByUsername;
    private Instant createdAt;
    private Long assignedToId;
    private String assignedToUsername;
}
