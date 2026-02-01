package com.example.teamtaskmanager.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.teamtaskmanager.entities.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByTeamId(Long teamId);

    List<Task> findByTeamIdAndAssignedToId(Long teamId, Long userId);

    List<Task> findByTeamIdAndCreatedById(Long teamId, Long userId);
}
