package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface TaskService {
    Task createTask(Task task, String createdByUserId);
    Page<Task> listTasks(String filter, Pageable pageable);
    Page<Task> searchTasks(String query, Pageable pageable);
    Page<Task> filterByStatus(Task.Status status, Pageable pageable);
    Page<Task> filterByPriority(Task.Priority priority, Pageable pageable);
    Page<Task> filterByAssignee(UUID assigneeId, Pageable pageable);
    Page<Task> filterByProject(UUID projectId, Pageable pageable);
    Page<Task> filterByTag(String tag, Pageable pageable);
    Optional<Task> getTask(UUID id);
    Task updateTask(UUID id, Task task);
    void deleteTask(UUID id);
    Task patchStatus(UUID id, Task.Status status);

    Task createSubTask(UUID parentId, Task subTask);
    java.util.Set<Task> listSubTasks(UUID parentId);

    Task addDependency(UUID taskId, UUID dependsOnId);
    Task removeDependency(UUID taskId, UUID dependsOnId);
    java.util.Set<Task> listDependencies(UUID taskId);

    Task createTemplate(Task template);
    java.util.List<Task> listTemplates();
    Task createTaskFromTemplate(UUID templateId, Task overrides);
}



