package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;

    @Override
    public Task createTask(Task task, String createdByUserId) {
        task.setId(null);
        task.setCreatedBy(UUID.fromString(createdByUserId));
        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(Instant.now());
        
        // If assignedTo is not set, default it to createdBy
        if (task.getAssignedTo() == null) {
            task.setAssignedTo(UUID.fromString(createdByUserId));
        }
        
        return taskRepository.save(task);
    }

    @Override
    public Page<Task> listTasks(String filter, Pageable pageable) {
        // Simple filter on title/description
        if (filter != null && !filter.isEmpty()) {
            return taskRepository.searchByText(filter, pageable);
        }
        return taskRepository.findAll(pageable);
    }

    @Override
    public Page<Task> searchTasks(String query, Pageable pageable) {
        return taskRepository.searchByText(query, pageable);
    }

    @Override
    public Page<Task> filterByStatus(Task.Status status, Pageable pageable) {
        return taskRepository.findByStatus(status, pageable);
    }

    @Override
    public Page<Task> filterByPriority(Task.Priority priority, Pageable pageable) {
        return taskRepository.findByPriority(priority, pageable);
    }

    @Override
    public Page<Task> filterByAssignee(UUID assigneeId, Pageable pageable) {
        return taskRepository.findByAssignedTo(assigneeId, pageable);
    }

    @Override
    public Page<Task> filterByProject(UUID projectId, Pageable pageable) {
        return taskRepository.findByProjectId(projectId, pageable);
    }

    @Override
    public Page<Task> filterByTag(String tag, Pageable pageable) {
        return taskRepository.findByTagsContaining(tag, pageable);
    }

    @Override
    public Optional<Task> getTask(UUID id) {
        return taskRepository.findById(id);
    }

    @Override
    public Task updateTask(UUID id, Task updated) {
        Task task = taskRepository.findById(id).orElseThrow();
        updated.setId(id);
        updated.setCreatedAt(task.getCreatedAt());
        updated.setUpdatedAt(Instant.now());
        return taskRepository.save(updated);
    }

    @Override
    public void deleteTask(UUID id) {
        taskRepository.deleteById(id);
    }

    @Override
    public Task patchStatus(UUID id, Task.Status status) {
        Task task = taskRepository.findById(id).orElseThrow();
        task.setStatus(status);
        task.setUpdatedAt(Instant.now());
        return taskRepository.save(task);
    }

    @Override
    public Task createSubTask(UUID parentId, Task subTask) {
        Task parent = taskRepository.findById(parentId).orElseThrow();
        subTask.setId(null);
        subTask.setParentTask(parent);
        subTask.setCreatedAt(Instant.now());
        subTask.setUpdatedAt(Instant.now());
        return taskRepository.save(subTask);
    }

    @Override
    public java.util.Set<Task> listSubTasks(UUID parentId) {
        Task parent = taskRepository.findById(parentId).orElseThrow();
        return parent.getSubTasks();
    }

    @Override
    public Task addDependency(UUID taskId, UUID dependsOnId) {
        Task task = taskRepository.findById(taskId).orElseThrow();
        Task dependsOn = taskRepository.findById(dependsOnId).orElseThrow();
        if (task.getDependencies() == null) task.setDependencies(new java.util.HashSet<>());
        task.getDependencies().add(dependsOn);
        return taskRepository.save(task);
    }

    @Override
    public Task removeDependency(UUID taskId, UUID dependsOnId) {
        Task task = taskRepository.findById(taskId).orElseThrow();
        Task dependsOn = taskRepository.findById(dependsOnId).orElseThrow();
        if (task.getDependencies() != null) {
            task.getDependencies().remove(dependsOn);
        }
        return taskRepository.save(task);
    }

    @Override
    public java.util.Set<Task> listDependencies(UUID taskId) {
        Task task = taskRepository.findById(taskId).orElseThrow();
        return task.getDependencies();
    }

    @Override
    public Task createTemplate(Task template) {
        template.setId(null);
        template.setIsTemplate(true);
        template.setCreatedAt(java.time.Instant.now());
        template.setUpdatedAt(java.time.Instant.now());
        return taskRepository.save(template);
    }

    @Override
    public java.util.List<Task> listTemplates() {
        return taskRepository.findAll().stream()
                .filter(Task::getIsTemplate)
                .toList();
    }

    @Override
    public Task createTaskFromTemplate(UUID templateId, Task overrides) {
        Task template = taskRepository.findById(templateId).orElseThrow();
        Task task = new Task();
        // Copy fields from template
        task.setTitle(overrides.getTitle() != null ? overrides.getTitle() : template.getTitle());
        task.setDescription(overrides.getDescription() != null ? overrides.getDescription() : template.getDescription());
        task.setStatus(overrides.getStatus() != null ? overrides.getStatus() : template.getStatus());
        task.setPriority(overrides.getPriority() != null ? overrides.getPriority() : template.getPriority());
        task.setDueDate(overrides.getDueDate() != null ? overrides.getDueDate() : template.getDueDate());
        task.setEstimatedHours(overrides.getEstimatedHours() != null ? overrides.getEstimatedHours() : template.getEstimatedHours());
        task.setActualHours(overrides.getActualHours() != null ? overrides.getActualHours() : template.getActualHours());
        task.setCreatedBy(overrides.getCreatedBy() != null ? overrides.getCreatedBy() : template.getCreatedBy());
        task.setAssignedTo(overrides.getAssignedTo() != null ? overrides.getAssignedTo() : template.getAssignedTo());
        task.setProjectId(overrides.getProjectId() != null ? overrides.getProjectId() : template.getProjectId());
        task.setTags(overrides.getTags() != null ? overrides.getTags() : template.getTags());
        task.setAttachments(overrides.getAttachments() != null ? overrides.getAttachments() : template.getAttachments());
        task.setCreatedAt(java.time.Instant.now());
        task.setUpdatedAt(java.time.Instant.now());
        task.setIsTemplate(false);
        task.setTemplateName(null);
        task.setTemplateDescription(null);
        // Recurrence fields
        task.setIsRecurring(overrides.getIsRecurring() != null ? overrides.getIsRecurring() : template.getIsRecurring());
        task.setRecurrencePattern(overrides.getRecurrencePattern() != null ? overrides.getRecurrencePattern() : template.getRecurrencePattern());
        task.setRecurrenceInterval(overrides.getRecurrenceInterval() != null ? overrides.getRecurrenceInterval() : template.getRecurrenceInterval());
        task.setRecurrenceEndDate(overrides.getRecurrenceEndDate() != null ? overrides.getRecurrenceEndDate() : template.getRecurrenceEndDate());
        return taskRepository.save(task);
    }
}



