package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.Team;
import com.example.taskmanagement.repository.TeamRepository;
import com.example.taskmanagement.service.TeamService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamServiceImpl implements TeamService {
    private final TeamRepository teamRepository;

    @Override
    @Transactional
    public Team createTeam(Team team) {
        team.setId(null);
        team.setCreatedAt(Instant.now());
        team.setUpdatedAt(Instant.now());
        if (team.getMembers() == null)
            team.setMembers(new java.util.HashSet<>());
        return teamRepository.save(team);
    }

    @Override
    public Page<Team> listTeams(String filter, Pageable pageable) {
        if (filter != null && !filter.isEmpty()) {
            return teamRepository.findByNameContainingIgnoreCase(filter, pageable);
        }
        return teamRepository.findAll(pageable);
    }

    @Override
    public Optional<Team> getTeam(UUID id) {
        return teamRepository.findById(id);
    }

    @Override
    @Transactional
    public Team updateTeam(UUID id, Team updated) {
        Team existing = teamRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Team not found"));
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setUpdatedAt(Instant.now());
        return teamRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteTeam(UUID id) {
        teamRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Team addMember(UUID teamId, UUID userId) {
        Team team = teamRepository.findById(teamId).orElseThrow(() -> new EntityNotFoundException("Team not found"));
        team.getMembers().add(userId);
        team.setUpdatedAt(Instant.now());
        return teamRepository.save(team);
    }

    @Override
    @Transactional
    public Team removeMember(UUID teamId, UUID userId) {
        Team team = teamRepository.findById(teamId).orElseThrow(() -> new EntityNotFoundException("Team not found"));
        team.getMembers().remove(userId);
        team.setUpdatedAt(Instant.now());
        return teamRepository.save(team);
    }

    @Override
    public Set<UUID> listMembers(UUID teamId) {
        Team team = teamRepository.findById(teamId).orElseThrow(() -> new EntityNotFoundException("Team not found"));
        return team.getMembers();
    }
}
