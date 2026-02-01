package com.example.teamtaskmanager.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.teamtaskmanager.dtos.AcceptInviteDto;
import com.example.teamtaskmanager.dtos.CreateInviteDto;
import com.example.teamtaskmanager.dtos.TeamCreateDto;
import com.example.teamtaskmanager.dtos.TeamInviteDto;
import com.example.teamtaskmanager.dtos.TeamMemberForSelectDto;
import com.example.teamtaskmanager.dtos.TeamMemberResponseDto;
import com.example.teamtaskmanager.entities.TeamInvite;
import com.example.teamtaskmanager.entities.TeamMember;
import com.example.teamtaskmanager.entities.User;
import com.example.teamtaskmanager.security.CustomUserDetails;
import com.example.teamtaskmanager.services.TeamInviteService;
import com.example.teamtaskmanager.services.TeamService;
import com.example.teamtaskmanager.services.UserService;

import lombok.RequiredArgsConstructor;

import java.time.Duration;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/teams")
public class TeamController {
    private final TeamService teamService;
    private final TeamInviteService teamInviteService;
    private final UserService userService;

    @PostMapping("/create")
    public ResponseEntity<Long> createTeam(@AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody TeamCreateDto dto) {

        Long teamId = teamService.createTeam(userDetails.getId(), dto);

        return ResponseEntity.ok(teamId);
    }

    @GetMapping("/my")
    public ResponseEntity<List<TeamMemberResponseDto>> getUserMemberships(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        List<TeamMemberResponseDto> memberships = teamService.getUserMemberships(userDetails.getId());

        return ResponseEntity.ok(memberships);
    }

    @PostMapping("/{teamId}/invites")
    public ResponseEntity<TeamInviteDto> createInvite(@PathVariable @NonNull Long teamId,
            @AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody CreateInviteDto dto) {

        User user = userService.getById(userDetails.getId());

        Duration expiresInHours = dto.getExpiresInHours() != null ? Duration.ofHours(dto.getExpiresInHours()) : null;

        TeamInvite invite = teamInviteService.createInvite(teamId, user, dto.getMaxUses(), expiresInHours);

        return ResponseEntity.ok(toInviteDto(invite));
    }

    @GetMapping("/{teamId}/invites")
    public ResponseEntity<List<TeamInviteDto>> getTeamInvites(@PathVariable @NonNull Long teamId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<TeamInvite> invites = teamInviteService.getTeamInvites(teamId);
        return ResponseEntity.ok(invites.stream().map(this::toInviteDto).toList());
    }

    @DeleteMapping("/{teamId}/invites/{inviteId}")
    public ResponseEntity<Void> revokeInvite(@PathVariable Long teamId, @PathVariable @NonNull Long inviteId) {
        teamInviteService.revokeInvite(inviteId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/invites/accept")
    public ResponseEntity<Void> joinTeam(@RequestBody AcceptInviteDto dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userService.getById(userDetails.getId());
        teamInviteService.acceptInvite(dto.getToken(), user);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{teamId}/members")
    public ResponseEntity<List<TeamMemberForSelectDto>> getTeamMembers(@PathVariable Long teamId) {
        List<TeamMemberForSelectDto> teamMembers = teamService.getTeamMembers(teamId).stream().map(this::toMemberDto)
                .toList();
        return ResponseEntity.ok(teamMembers);
    }

    private TeamMemberForSelectDto toMemberDto(TeamMember member) {
        return new TeamMemberForSelectDto(member.getUser().getId(), member.getUser().getUsername(), member.getRole());
    }

    private TeamInviteDto toInviteDto(TeamInvite invite) {
        return new TeamInviteDto(
                invite.getId(),
                invite.getToken(),
                "http://localhost:8080/join/" + invite.getToken(),
                invite.getExpiresAt(),
                invite.getMaxUses(),
                invite.getCurrentUses(),
                invite.isRevoked());
    }
}
