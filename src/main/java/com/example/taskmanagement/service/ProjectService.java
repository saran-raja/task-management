package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ProjectService {
    Project createProject(Project project, String ownerId);
    Page<Project> listProjects(String filter, Pageable pageable);
    Optional<Project> getProject(UUID id);
    Project updateProject(UUID id, Project project);
    void deleteProject(UUID id);
    Project addMember(UUID projectId, UUID userId);
    Project removeMember(UUID projectId, UUID userId);
    Set<UUID> listMembers(UUID projectId);
}
