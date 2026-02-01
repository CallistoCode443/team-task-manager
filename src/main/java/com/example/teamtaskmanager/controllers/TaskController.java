package com.example.teamtaskmanager.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.teamtaskmanager.dtos.TaskCreateDto;
import com.example.teamtaskmanager.dtos.TaskResponseDto;
import com.example.teamtaskmanager.dtos.TaskStatusUpdateDto;
import com.example.teamtaskmanager.dtos.TaskUpdateDto;
import com.example.teamtaskmanager.entities.Task;
import com.example.teamtaskmanager.enums.TaskPriority;
import com.example.teamtaskmanager.enums.TaskStatus;
import com.example.teamtaskmanager.security.CustomUserDetails;
import com.example.teamtaskmanager.services.TaskService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponseDto> createTask(
            @Valid @RequestBody TaskCreateDto dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Task task = taskService.createTask(dto, userDetails.getId());

        return ResponseEntity.ok(toDto(task));
    }

    @GetMapping
    public ResponseEntity<List<TaskResponseDto>> getTasks(@RequestParam Long teamId,
            @RequestParam(defaultValue = "all-tasks") String tab, @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<TaskResponseDto> tasks = taskService.getFilteredTasks(teamId, userDetails.getId(), tab, status, priority)
                .stream().map(this::toDto).toList();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponseDto> getTask(@PathVariable Long taskId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Task task = taskService.getTaskByIdForUser(taskId, userDetails.getId());
        return ResponseEntity.ok(toDto(task));
    }

    @PatchMapping("/{taskId}/status")
    public ResponseEntity<TaskResponseDto> updateTaskStatus(@PathVariable Long taskId,
            @RequestBody TaskStatusUpdateDto dto, @AuthenticationPrincipal CustomUserDetails userDetails) {
        Task task = taskService.updateTaskStatus(taskId, dto.getNewStatus(), userDetails.getId());
        return ResponseEntity.ok(toDto(task));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponseDto> updateTask(@PathVariable Long taskId, @RequestBody TaskUpdateDto dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Task task = taskService.updateTask(taskId, dto, userDetails.getId());
        return ResponseEntity.ok(toDto(task));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        taskService.deleteTask(taskId, userDetails.getId());
        return ResponseEntity.ok().build();
    }

    private TaskResponseDto toDto(Task task) {
        TaskResponseDto dto = new TaskResponseDto();
        dto.setTaskId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setPriority(task.getPriority());
        dto.setStatus(task.getStatus());
        dto.setTeamId(task.getTeam().getId());
        dto.setDueDate(task.getDeadline());
        dto.setCreatedById(task.getCreatedBy().getId());
        dto.setCreatedByUsername(task.getCreatedBy().getUsername());
        dto.setCreatedAt(task.getCreatedAt());

        if (task.getAssignedTo() != null) {
            dto.setAssignedToId(task.getAssignedTo().getId());
            dto.setAssignedToUsername(task.getAssignedTo().getUsername());
        }

        return dto;
    }
}
