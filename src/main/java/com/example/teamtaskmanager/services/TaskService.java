package com.example.teamtaskmanager.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.teamtaskmanager.dtos.TaskCreateDto;
import com.example.teamtaskmanager.dtos.TaskUpdateDto;
import com.example.teamtaskmanager.entities.Task;
import com.example.teamtaskmanager.entities.Team;
import com.example.teamtaskmanager.entities.TeamMember;
import com.example.teamtaskmanager.entities.User;
import com.example.teamtaskmanager.enums.Role;
import com.example.teamtaskmanager.enums.TaskPriority;
import com.example.teamtaskmanager.enums.TaskStatus;
import com.example.teamtaskmanager.exceptions.ApiException;
import com.example.teamtaskmanager.repositories.TaskRepository;
import com.example.teamtaskmanager.repositories.TeamMemberRepository;
import com.example.teamtaskmanager.repositories.TeamRepository;
import com.example.teamtaskmanager.repositories.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    @Transactional
    public Task createTask(TaskCreateDto dto, Long creatorId) {
        checkTeamMembership(creatorId, dto.getTeamId());

        Team team = teamRepository.findById(dto.getTeamId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Команда не найдена"));

        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setPriority(dto.getPriority());
        task.setDeadline(dto.getDueDate());
        task.setStatus(TaskStatus.TODO);
        task.setTeam(team);
        task.setCreatedBy(creator);

        if (dto.getAssignedToId() != null) {
            checkTeamMembership(dto.getAssignedToId(), dto.getTeamId());
            User assignee = userRepository.findById(dto.getAssignedToId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Исполнитель не найден"));
            task.setAssignedTo(assignee);
        }

        return taskRepository.save(task);
    }

    public List<Task> getFilteredTasks(Long teamId, Long userId, String tab, TaskStatus status, TaskPriority priority) {
        List<Task> tasks;

        checkTeamMembership(userId, teamId);

        if (tab.equals("my-tasks")) {
            tasks = taskRepository.findByTeamIdAndAssignedToId(teamId, userId);
        } else if (tab.equals("created-by-me")) {
            tasks = taskRepository.findByTeamIdAndCreatedById(teamId, userId);
        } else {
            tasks = taskRepository.findByTeamId(teamId);
        }

        return tasks.stream()
                .filter(task -> status == null || task.getStatus() == status)
                .filter(task -> priority == null || task.getPriority() == priority)
                .collect(Collectors.toList());
    }

    @Transactional
    public Task updateTaskStatus(Long taskId, TaskStatus newStatus, Long userId) {
        Task task = getTaskById(taskId);

        TeamMember member = getTeamMember(userId, task.getTeam().getId());

        boolean isAssignee = task.getAssignedTo() != null &&
                task.getAssignedTo().getId().equals(userId);

        if (!task.getCreatedBy().getId().equals(userId) && !isAssignee &&
                member.getRole() != Role.OWNER
                && member.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Недостаточно прав");
        }

        task.setStatus(newStatus);
        return taskRepository.save(task);
    }

    @Transactional
    public void deleteTask(Long taskId, Long userId) {
        Task task = getTaskById(taskId);

        TeamMember member = getTeamMember(userId, task.getTeam().getId());

        checkTaskEditPermission(task, member);

        taskRepository.delete(task);
    }

    @Transactional
    public Task updateTask(Long taskId, TaskUpdateDto dto, Long userId) {
        Task task = getTaskById(taskId);
        TeamMember member = getTeamMember(userId, task.getTeam().getId());

        checkTaskEditPermission(task, member);

        if (dto.getTitle() != null) {
            task.setTitle(dto.getTitle());
        }

        if (dto.getDeadline() != null) {
            task.setDeadline(dto.getDeadline());
        }

        if (dto.getDescription() != null) {
            task.setDescription(dto.getDescription());
        }

        if (dto.getPriority() != null) {
            task.setPriority(dto.getPriority());
        }

        if (dto.getAssigneeId() != null) {
            checkTeamMembership(dto.getAssigneeId(), task.getTeam().getId());
            User assignee = userRepository.findById(dto.getAssigneeId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
            task.setAssignedTo(assignee);
        }

        return taskRepository.save(task);
    }

    public Task getTaskByIdForUser(Long taskId, Long userId) {
        Task task = getTaskById(taskId);

        checkTeamMembership(userId, task.getTeam().getId());

        return task;
    }

    private void checkTeamMembership(Long userId, Long teamId) {
        if (!teamMemberRepository.existsByUserIdAndTeamId(userId, teamId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Исполнитель не состоит в команде");
        }
    }

    private void checkTaskEditPermission(Task task, TeamMember member) {
        if (!task.getCreatedBy().getId().equals(member.getUser().getId()) &&
                member.getRole() != Role.OWNER &&
                member.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Недостаточно прав");
        }
    }

    private Task getTaskById(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Задача не найдена"));
    }

    private TeamMember getTeamMember(Long userId, Long teamId) {
        return teamMemberRepository.findByUserIdAndTeamId(userId, teamId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Вы не состоите в команде"));
    }
}
