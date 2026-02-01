package com.example.teamtaskmanager.dtos;

import com.example.teamtaskmanager.enums.TaskStatus;

import lombok.Data;

@Data
public class TaskStatusUpdateDto {
    private TaskStatus newStatus;
}
