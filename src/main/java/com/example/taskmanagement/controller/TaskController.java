package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.taskmanagement.utility.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;
import java.util.Set;

/**
 * REST controller for managing tasks.
 * Provides endpoints for creating, retrieving, updating, and deleting tasks,
 * as well as searching and filtering tasks.
 */
@Tag(name = "Tasks", description = "Endpoints for task management operations")
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    @Autowired
    private JwtUtil jwtUtil;
    private final TaskService taskService;

    @Operation(
        summary = "Create a new task",
        description = "Creates a new task with the provided details. The creator is automatically set to the authenticated user."
    )
    @PostMapping
    public ResponseEntity<Task> create(@Valid @RequestBody Task task) {
        // Extract userId from SecurityContext (set by JwtAuthenticationFilter)
        String userId = (String) org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(taskService.createTask(task, userId));
    }

    @Operation(
        summary = "List all tasks",
        description = "Retrieves a paginated list of tasks with optional filtering. " +
                    "Results can be filtered by status, priority, or assignee."
    )
    @GetMapping
    public ResponseEntity<Page<Task>> list(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(value = "page", defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "20")
            @RequestParam(value = "size", defaultValue = "20") int size,
            
            @Parameter(description = "Filter criteria (e.g., 'status:OPEN,priority:HIGH')", example = "status:OPEN")
            @RequestParam(value = "filter", required = false) String filter
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(taskService.listTasks(filter, pageable));
    }

    @Operation(
        summary = "Search tasks",
        description = "Performs a full-text search across task titles and descriptions. " +
                    "Results are returned in a paginated format."
    )
    @GetMapping("/search")
    public ResponseEntity<Page<Task>> search(
            @Parameter(description = "Search query string", required = true, example = "urgent meeting")
            @RequestParam("q") String query,
            
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(value = "page", defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "20")
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(taskService.searchTasks(query, pageable));
    }

    // Advanced filter endpoints
    @GetMapping("/filter/status")
    public ResponseEntity<Page<Task>> filterByStatus(
            @RequestParam("status") Task.Status status,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(taskService.filterByStatus(status, pageable));
    }

    @GetMapping("/filter/priority")
    public ResponseEntity<Page<Task>> filterByPriority(
            @RequestParam("priority") Task.Priority priority,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(taskService.filterByPriority(priority, pageable));
    }

    @GetMapping("/filter/assignee")
    public ResponseEntity<Page<Task>> filterByAssignee(
            @RequestParam("assigneeId") UUID assigneeId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(taskService.filterByAssignee(assigneeId, pageable));
    }

    @GetMapping("/filter/project")
    public ResponseEntity<Page<Task>> filterByProject(
            @RequestParam("projectId") UUID projectId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(taskService.filterByProject(projectId, pageable));
    }

    @GetMapping("/filter/tag")
    public ResponseEntity<Page<Task>> filterByTag(
            @RequestParam("tag") String tag,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(taskService.filterByTag(tag, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> get(@PathVariable UUID id) {
        return taskService.getTask(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> update(@PathVariable UUID id, @Valid @RequestBody Task task) {
        return ResponseEntity.ok(taskService.updateTask(id, task));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Task> patchStatus(@PathVariable UUID id, @RequestParam Task.Status status) {
        return ResponseEntity.ok(taskService.patchStatus(id, status));
    }

    // --- Sub-task endpoints ---
    @PostMapping("/{parentId}/subtasks")
    public ResponseEntity<Task> createSubTask(
            @PathVariable UUID parentId,
            @Valid @RequestBody Task subTask
    ) {
        return ResponseEntity.ok(taskService.createSubTask(parentId, subTask));
    }

    @GetMapping("/{parentId}/subtasks")
    public ResponseEntity<Set<Task>> listSubTasks(@PathVariable UUID parentId) {
        return ResponseEntity.ok(taskService.listSubTasks(parentId));
    }

    // --- Task dependency endpoints ---
    @PostMapping("/{taskId}/dependencies/{dependsOnId}")
    public ResponseEntity<Task> addDependency(@PathVariable UUID taskId, @PathVariable UUID dependsOnId) {
        return ResponseEntity.ok(taskService.addDependency(taskId, dependsOnId));
    }

    @DeleteMapping("/{taskId}/dependencies/{dependsOnId}")
    public ResponseEntity<Task> removeDependency(@PathVariable UUID taskId, @PathVariable UUID dependsOnId) {
        return ResponseEntity.ok(taskService.removeDependency(taskId, dependsOnId));
    }

    @GetMapping("/{taskId}/dependencies")
    public ResponseEntity<Set<Task>> listDependencies(@PathVariable UUID taskId) {
        return ResponseEntity.ok(taskService.listDependencies(taskId));
    }

    // --- Task template endpoints ---
    @PostMapping("/templates")
    public ResponseEntity<Task> createTemplate(@Valid @RequestBody Task template) {
        return ResponseEntity.ok(taskService.createTemplate(template));
    }

    @GetMapping("/templates")
    public ResponseEntity<java.util.List<Task>> listTemplates() {
        return ResponseEntity.ok(taskService.listTemplates());
    }

    @PostMapping("/from-template/{templateId}")
    public ResponseEntity<Task> createTaskFromTemplate(@PathVariable UUID templateId, @RequestBody Task overrides) {
        return ResponseEntity.ok(taskService.createTaskFromTemplate(templateId, overrides));
    }
}



