package com.example.teamtaskmanager.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.teamtaskmanager.entities.TeamMember;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    Optional<TeamMember> findByUserIdAndTeamId(Long userId, Long teamId);

    @Query("SELECT tm FROM TeamMember tm JOIN FETCH tm.team WHERE tm.user.id = :userId")
    List<TeamMember> findAllByUserIdWithTeam(@Param("userId") Long userId);
    
    boolean existsByUserIdAndTeamId(Long userId, Long teamId);

    List<TeamMember> findAllByTeamId(Long teamId);
}
