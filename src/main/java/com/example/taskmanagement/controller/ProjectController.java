package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Set;
import java.util.UUID;

/**
 * REST controller for managing projects.
 * Provides endpoints for creating, retrieving, updating, and deleting projects,
 * as well as managing project members.
 */
@Tag(name = "Projects", description = "Endpoints for project management")
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projectService;

    @Operation(
        summary = "Create a new project",
        description = "Creates a new project with the provided details. The authenticated user is set as the project owner.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully created project"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
        }
    )
    @PostMapping
    public ResponseEntity<Project> create(
            @Parameter(description = "Project details", required = true)
            @Valid @RequestBody Project project
    ) {
        String ownerId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(projectService.createProject(project, ownerId));
    }

    @Operation(
        summary = "List all projects",
        description = "Retrieves a paginated list of projects with optional filtering.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved projects")
        }
    )
    @GetMapping
    public ResponseEntity<Page<Project>> list(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(value = "page", defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "20")
            @RequestParam(value = "size", defaultValue = "20") int size,
            
            @Parameter(description = "Filter criteria (e.g., 'status:ACTIVE')", example = "status:ACTIVE")
            @RequestParam(value = "filter", required = false) String filter
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(projectService.listProjects(filter, pageable));
    }

    @Operation(
        summary = "Get project by ID",
        description = "Retrieves detailed information about a specific project.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved project"),
            @ApiResponse(responseCode = "404", description = "Project not found")
        }
    )
    @GetMapping("/{id}")
    public ResponseEntity<Project> get(
            @Parameter(description = "Project ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        return projectService.getProject(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Update project",
        description = "Updates an existing project with new information. Only project owners can update projects.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully updated project"),
            @ApiResponse(responseCode = "403", description = "Not authorized to update this project"),
            @ApiResponse(responseCode = "404", description = "Project not found")
        }
    )
    @PutMapping("/{id}")
    public ResponseEntity<Project> update(
            @Parameter(description = "Project ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            
            @Parameter(description = "Updated project details", required = true)
            @Valid @RequestBody Project project) {
        return ResponseEntity.ok(projectService.updateProject(id, project));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/members/{userId}")
    public ResponseEntity<Project> addMember(@PathVariable UUID id, @PathVariable UUID userId) {
        return ResponseEntity.ok(projectService.addMember(id, userId));
    }

    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<Project> removeMember(@PathVariable UUID id, @PathVariable UUID userId) {
        return ResponseEntity.ok(projectService.removeMember(id, userId));
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<Set<UUID>> listMembers(@PathVariable UUID id) {
        return ResponseEntity.ok(projectService.listMembers(id));
    }
}
