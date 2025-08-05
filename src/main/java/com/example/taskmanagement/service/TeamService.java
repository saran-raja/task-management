package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Team;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TeamService {
    Team createTeam(Team team);
    Page<Team> listTeams(String filter, Pageable pageable);
    Optional<Team> getTeam(UUID id);
    Team updateTeam(UUID id, Team team);
    void deleteTeam(UUID id);
    Team addMember(UUID teamId, UUID userId);
    Team removeMember(UUID teamId, UUID userId);
    Set<UUID> listMembers(UUID teamId);
}
