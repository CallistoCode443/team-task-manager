package com.example.teamtaskmanager.services;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import com.example.teamtaskmanager.entities.Team;
import com.example.teamtaskmanager.entities.TeamInvite;
import com.example.teamtaskmanager.entities.TeamMember;
import com.example.teamtaskmanager.entities.User;
import com.example.teamtaskmanager.enums.Role;
import com.example.teamtaskmanager.exceptions.ApiException;
import com.example.teamtaskmanager.repositories.TeamInviteRepository;
import com.example.teamtaskmanager.repositories.TeamMemberRepository;
import com.example.teamtaskmanager.repositories.TeamRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeamInviteService {
    private final TeamInviteRepository teamInviteRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;

    @Transactional
    public TeamInvite createInvite(@NonNull Long teamId, User creator, Integer maxUses, Duration expiresInHours) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Команда не найдена"));

        TeamInvite invite = new TeamInvite();
        invite.setToken(generateToken());
        invite.setTeam(team);
        invite.setCreatedBy(creator);
        invite.setExpiresAt(expiresInHours != null ? Instant.now().plus(expiresInHours) : null);
        invite.setMaxUses(maxUses);

        return teamInviteRepository.save(invite);
    }

    private String generateToken() {
        String token;

        do {
            token = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        } while (teamInviteRepository.existsByToken(token));

        return token;
    }

    @Transactional
    public void acceptInvite(String token, User user) {
        TeamInvite invite = teamInviteRepository.findByToken(token)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Токен для приглашения не найден"));

        if (!invite.isValid()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Токен для приглашения истёк или отозван");
        }

        if (teamMemberRepository.existsByUserIdAndTeamId(user.getId(), invite.getTeam().getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Пользователь уже состоит в этой команде");
        }

        TeamMember member = new TeamMember();
        member.setRole(Role.MEMBER);
        member.setTeam(invite.getTeam());
        member.setUser(user);
        teamMemberRepository.save(member);

        invite.setCurrentUses(invite.getCurrentUses() + 1);
        teamInviteRepository.save(invite);
    }

    @Transactional
    public void revokeInvite(@NonNull Long inviteId) {
        TeamInvite invite = teamInviteRepository.findById(inviteId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Токен для приглашения не найден"));

        invite.setRevoked(true);
        teamInviteRepository.save(invite);
    }

    public List<TeamInvite> getTeamInvites(Long teamId) {
        return teamInviteRepository.findByTeamIdAndRevokedFalse(teamId);
    }
}