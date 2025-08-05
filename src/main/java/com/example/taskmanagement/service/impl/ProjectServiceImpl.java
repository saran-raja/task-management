package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.repository.ProjectRepository;
import com.example.taskmanagement.service.ProjectService;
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
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;

    @Override
    @Transactional
    public Project createProject(Project project, String ownerId) {
        project.setId(null);
        project.setOwner(UUID.fromString(ownerId));
        project.setCreatedAt(Instant.now());
        project.setUpdatedAt(Instant.now());
        if (project.getTeam() == null)
            project.setTeam(new java.util.HashSet<>());
        project.getTeam().add(UUID.fromString(ownerId));
        return projectRepository.save(project);
    }

    @Override
    public Page<Project> listProjects(String filter, Pageable pageable) {
        if (filter != null && !filter.isEmpty()) {
            return projectRepository.findByNameContainingIgnoreCase(filter, pageable);
        }
        return projectRepository.findAll(pageable);
    }

    @Override
    public Optional<Project> getProject(UUID id) {
        return projectRepository.findById(id);
    }

    @Override
    @Transactional
    public Project updateProject(UUID id, Project updated) {
        Project existing = projectRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Project not found"));
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setStatus(updated.getStatus());
        existing.setStartDate(updated.getStartDate());
        existing.setEndDate(updated.getEndDate());
        existing.setUpdatedAt(Instant.now());
        return projectRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteProject(UUID id) {
        projectRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Project addMember(UUID projectId, UUID userId) {
        Project project = projectRepository.findById(projectId).orElseThrow(() -> new EntityNotFoundException("Project not found"));
        project.getTeam().add(userId);
        project.setUpdatedAt(Instant.now());
        return projectRepository.save(project);
    }

    @Override
    @Transactional
    public Project removeMember(UUID projectId, UUID userId) {
        Project project = projectRepository.findById(projectId).orElseThrow(() -> new EntityNotFoundException("Project not found"));
        project.getTeam().remove(userId);
        project.setUpdatedAt(Instant.now());
        return projectRepository.save(project);
    }

    @Override
    public Set<UUID> listMembers(UUID projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow(() -> new EntityNotFoundException("Project not found"));
        return project.getTeam();
    }
}
