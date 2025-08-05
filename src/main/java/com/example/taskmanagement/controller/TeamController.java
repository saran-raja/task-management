package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.Team;
import com.example.taskmanagement.service.TeamService;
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

import java.util.Set;
import java.util.UUID;

/**
 * REST controller for managing teams.
 * Provides endpoints for creating, retrieving, updating, and deleting teams,
 * as well as managing team members.
 */
@Tag(name = "Teams", description = "Endpoints for team management")
@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {
    private final TeamService teamService;

    @Operation(
        summary = "Create a new team",
        description = "Creates a new team with the provided details.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully created team"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
        }
    )
    @PostMapping
    public ResponseEntity<Team> create(
            @Parameter(description = "Team details", required = true)
            @Valid @RequestBody Team team) {
        return ResponseEntity.ok(teamService.createTeam(team));
    }

    @Operation(
        summary = "List all teams",
        description = "Retrieves a paginated list of teams with optional filtering.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved teams")
        }
    )
    @GetMapping
    public ResponseEntity<Page<Team>> list(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(value = "page", defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "20")
            @RequestParam(value = "size", defaultValue = "20") int size,
            
            @Parameter(description = "Filter criteria (e.g., 'name:backend')", example = "name:backend")
            @RequestParam(value = "filter", required = false) String filter
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(teamService.listTeams(filter, pageable));
    }

    @Operation(
        summary = "Get team by ID",
        description = "Retrieves detailed information about a specific team.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved team"),
            @ApiResponse(responseCode = "404", description = "Team not found")
        }
    )
    @GetMapping("/{id}")
    public ResponseEntity<Team> get(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        return teamService.getTeam(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Update team",
        description = "Updates an existing team with new information.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully updated team"),
            @ApiResponse(responseCode = "404", description = "Team not found")
        }
    )
    @PutMapping("/{id}")
    public ResponseEntity<Team> update(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            
            @Parameter(description = "Updated team details", required = true)
            @Valid @RequestBody Team team) {
        return ResponseEntity.ok(teamService.updateTeam(id, team));
    }

    @Operation(
        summary = "Delete team",
        description = "Deletes a team by its ID. This operation cannot be undone.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Successfully deleted team"),
            @ApiResponse(responseCode = "404", description = "Team not found")
        }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        teamService.deleteTeam(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Add member to team",
        description = "Adds a user to the specified team.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully added member"),
            @ApiResponse(responseCode = "404", description = "Team or user not found")
        }
    )
    @PostMapping("/{id}/members/{userId}")
    public ResponseEntity<Void> addMember(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            
            @Parameter(description = "User ID to add to the team", required = true, example = "223e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID userId) {
        teamService.addMember(id, userId);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Remove member from team",
        description = "Removes a user from the specified team.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Successfully removed member"),
            @ApiResponse(responseCode = "404", description = "Team or user not found")
        }
    )
    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<Void> removeMember(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            
            @Parameter(description = "User ID to remove from the team", required = true, example = "223e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID userId) {
        teamService.removeMember(id, userId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "List team members",
        description = "Retrieves a list of user IDs that are members of the specified team.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved team members"),
            @ApiResponse(responseCode = "404", description = "Team not found")
        }
    )
    @GetMapping("/{id}/members")
    public ResponseEntity<Set<UUID>> listMembers(
            @Parameter(description = "Team ID", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        return ResponseEntity.ok(teamService.listMembers(id));
    }
}
