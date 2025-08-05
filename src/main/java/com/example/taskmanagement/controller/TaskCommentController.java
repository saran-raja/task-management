package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.TaskComment;
import com.example.taskmanagement.service.TaskCommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing task comments.
 * Provides endpoints for adding, retrieving, updating, and deleting comments on tasks.
 */
@Tag(name = "Task Comments", description = "Endpoints for managing task comments")
@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
@RequiredArgsConstructor
public class TaskCommentController {
    private final TaskCommentService commentService;

    @Operation(
        summary = "Add a comment to a task",
        description = "Adds a new comment to the specified task. The authenticated user is set as the comment author.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully added comment"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "Task not found")
        }
    )
    @PostMapping
    public ResponseEntity<TaskComment> addComment(
            @Parameter(description = "ID of the task to comment on", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID taskId,
            
            @Parameter(description = "Comment details", required = true)
            @Valid @RequestBody TaskComment comment) {
        String authorId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        comment.setTaskId(taskId);
        return ResponseEntity.ok(commentService.addComment(comment, authorId));
    }

    @Operation(
        summary = "List all comments for a task",
        description = "Retrieves all comments for the specified task, ordered by creation date (newest first).",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved comments"),
            @ApiResponse(responseCode = "404", description = "Task not found")
        }
    )
    @GetMapping
    public ResponseEntity<List<TaskComment>> list(
            @Parameter(description = "ID of the task to get comments for", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID taskId) {
        return ResponseEntity.ok(commentService.listComments(taskId));
    }

    @Operation(
        summary = "Get a specific comment",
        description = "Retrieves a specific comment by its ID.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved comment"),
            @ApiResponse(responseCode = "404", description = "Comment or task not found")
        }
    )
    @GetMapping("/{commentId}")
    public ResponseEntity<TaskComment> get(
            @Parameter(description = "ID of the task that contains the comment", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID taskId,
            
            @Parameter(description = "ID of the comment to retrieve", required = true, example = "223e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID commentId) {
        Optional<TaskComment> comment = commentService.getComment(commentId);
        return comment.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Update a comment",
        description = "Updates the content of an existing comment. Only the comment author can update it.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully updated comment"),
            @ApiResponse(responseCode = "403", description = "Not authorized to update this comment"),
            @ApiResponse(responseCode = "404", description = "Comment not found")
        }
    )
    @PutMapping("/{commentId}")
    public ResponseEntity<TaskComment> update(
            @Parameter(description = "ID of the task that contains the comment", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID taskId,
            
            @Parameter(description = "ID of the comment to update", required = true, example = "223e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID commentId,
            
            @Parameter(description = "New content for the comment", required = true, example = "Updated comment text")
            @RequestBody String content) {
        String authorId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(commentService.updateComment(commentId, content, authorId));
    }

    @Operation(
        summary = "Delete a comment",
        description = "Deletes a comment by its ID. Only the comment author can delete it.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Successfully deleted comment"),
            @ApiResponse(responseCode = "403", description = "Not authorized to delete this comment"),
            @ApiResponse(responseCode = "404", description = "Comment not found")
        }
    )
    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID of the task that contains the comment", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID taskId,
            
            @Parameter(description = "ID of the comment to delete", required = true, example = "223e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID commentId) {
        String authorId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        commentService.deleteComment(commentId, authorId);
        return ResponseEntity.noContent().build();
    }
}
