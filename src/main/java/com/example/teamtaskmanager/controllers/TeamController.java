package com.example.teamtaskmanager.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.teamtaskmanager.dtos.TeamCreateDto;
import com.example.teamtaskmanager.dtos.TeamMemberResponseDto;
import com.example.teamtaskmanager.entities.TeamMember;
import com.example.teamtaskmanager.security.CustomUserDetails;
import com.example.teamtaskmanager.services.TeamService;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/teams")
public class TeamController {
    private final TeamService teamService;

    @PostMapping("/create")
    public ResponseEntity<Long> createTeam(@AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody TeamCreateDto dto) {

        Long teamId = teamService.createTeam(userDetails.getId(), dto);

        return ResponseEntity.ok(teamId);
    }

    @GetMapping("/my")
    public ResponseEntity<List<TeamMemberResponseDto>> getUserMemberships(@AuthenticationPrincipal CustomUserDetails userDetails) {

        List<TeamMemberResponseDto> memberships = teamService.getUserMemberships(userDetails.getId());

        return ResponseEntity.ok(memberships);
    }
}
