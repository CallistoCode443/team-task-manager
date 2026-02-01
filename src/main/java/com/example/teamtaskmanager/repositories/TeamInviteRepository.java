package com.example.teamtaskmanager.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.teamtaskmanager.entities.TeamInvite;

@Repository
public interface TeamInviteRepository extends JpaRepository<TeamInvite, Long> {
    Optional<TeamInvite> findByToken(String token);

    List<TeamInvite> findByTeamId(Long teamId);

    List<TeamInvite> findByTeamIdAndRevokedFalse(Long teamId);

    boolean existsByToken(String token);
}
