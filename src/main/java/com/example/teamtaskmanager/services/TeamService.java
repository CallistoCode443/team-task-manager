package com.example.teamtaskmanager.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.teamtaskmanager.dtos.TeamCreateDto;
import com.example.teamtaskmanager.dtos.TeamMemberResponseDto;
import com.example.teamtaskmanager.entities.Team;
import com.example.teamtaskmanager.entities.TeamMember;
import com.example.teamtaskmanager.entities.User;
import com.example.teamtaskmanager.enums.Role;
import com.example.teamtaskmanager.repositories.TeamMemberRepository;
import com.example.teamtaskmanager.repositories.TeamRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeamService {
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserService userService;

    public Long createTeam(Long userId, TeamCreateDto dto) {
        Team team = new Team();
        team.setName(dto.getName());
        team = teamRepository.save(team);

        User owner = userService.getById(userId);

        TeamMember ownerMember = new TeamMember();
        ownerMember.setTeam(team);
        ownerMember.setUser(owner);
        ownerMember.setRole(Role.OWNER);
        teamMemberRepository.save(ownerMember);

        return team.getId();
    }

    public List<String> getUserAuthorities(Long userId) {
        return teamMemberRepository.findAllByUserIdWithTeam(userId).stream()
                .map(m -> "TEAM_" + m.getTeam().getId() + "_" + m.getRole().name())
                .collect(Collectors.toList());
    }

    public List<TeamMemberResponseDto> getUserMemberships(Long userId) {
        return teamMemberRepository.findAllByUserIdWithTeam(userId).stream()
        .map(tm -> new TeamMemberResponseDto(
            tm.getId(), 
            tm.getTeam().getId(), 
            tm.getTeam().getName(), 
            tm.getRole(), 
            tm.getJoinedAt()
        )).collect(Collectors.toList());
    }

    public List<TeamMember> getTeamMembers(Long teamId) {
        return teamMemberRepository.findAllByTeamId(teamId);
    }
}
