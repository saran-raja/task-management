package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.ProjectRepository;
import com.example.taskmanagement.repository.TeamRepository;
import com.example.taskmanagement.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;

    @Override
    public Map<String, Object> getProductivityMetrics(UUID userId, Instant from, Instant to) {
        // Example: tasks completed, overdue, created, etc.
        List<Task> all = taskRepository.findAll();
        long completed = all.stream().filter(t -> t.getAssignedTo() != null && t.getAssignedTo().equals(userId) && t.getStatus() == Task.Status.DONE && t.getUpdatedAt() != null && !t.getUpdatedAt().isBefore(from) && !t.getUpdatedAt().isAfter(to)).count();
        long created = all.stream().filter(t -> t.getCreatedBy().equals(userId) && t.getCreatedAt() != null && !t.getCreatedAt().isBefore(from) && !t.getCreatedAt().isAfter(to)).count();
        long overdue = all.stream().filter(t -> t.getAssignedTo() != null && t.getAssignedTo().equals(userId) && t.getStatus() != Task.Status.DONE && t.getDueDate() != null && t.getDueDate().isBefore(Instant.now())).count();
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("completed", completed);
        metrics.put("created", created);
        metrics.put("overdue", overdue);
        return metrics;
    }

    @Override
    public Map<String, Object> getProjectSummary(UUID projectId) {
        // Example: total tasks, completed, in progress, overdue
        List<Task> all = taskRepository.findAll();
        List<Task> projectTasks = all.stream().filter(t -> projectId.equals(t.getProjectId())).collect(Collectors.toList());
        long total = projectTasks.size();
        long completed = projectTasks.stream().filter(t -> t.getStatus() == Task.Status.DONE).count();
        long inProgress = projectTasks.stream().filter(t -> t.getStatus() == Task.Status.IN_PROGRESS).count();
        long overdue = projectTasks.stream().filter(t -> t.getStatus() != Task.Status.DONE && t.getDueDate() != null && t.getDueDate().isBefore(Instant.now())).count();
        Map<String, Object> summary = new HashMap<>();
        summary.put("total", total);
        summary.put("completed", completed);
        summary.put("inProgress", inProgress);
        summary.put("overdue", overdue);
        return summary;
    }

    @Override
    public Map<String, Object> getOverdueTasks(UUID userId) {
        List<Task> all = taskRepository.findAll();
        List<Task> overdue = all.stream().filter(t -> t.getAssignedTo() != null && t.getAssignedTo().equals(userId) && t.getStatus() != Task.Status.DONE && t.getDueDate() != null && t.getDueDate().isBefore(Instant.now())).collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>();
        result.put("count", overdue.size());
        result.put("tasks", overdue);
        return result;
    }

    @Override
    public Map<String, Object> getTeamWorkload(UUID teamId) {
        // Example: number of tasks assigned to each member
        var teamOpt = teamRepository.findById(teamId);
        if (teamOpt.isEmpty()) return Collections.emptyMap();
        var team = teamOpt.get();
        List<Task> all = taskRepository.findAll();
        Map<UUID, Long> workload = new HashMap<>();
        for (UUID member : team.getMembers()) {
            long count = all.stream().filter(t -> t.getAssignedTo() != null && t.getAssignedTo().equals(member) && t.getStatus() != Task.Status.DONE).count();
            workload.put(member, count);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("workload", workload);
        return result;
    }
}
