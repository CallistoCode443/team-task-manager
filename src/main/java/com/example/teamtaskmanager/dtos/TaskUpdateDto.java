package com.example.teamtaskmanager.dtos;

import java.time.Instant;

import com.example.teamtaskmanager.enums.TaskPriority;

import lombok.Data;

@Data
public class TaskUpdateDto {
    private String title;
    private String description;
    private Instant deadline;
    private TaskPriority priority;
    private Long assigneeId;
}
