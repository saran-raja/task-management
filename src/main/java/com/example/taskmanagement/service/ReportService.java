package com.example.taskmanagement.service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public interface ReportService {
    Map<String, Object> getProductivityMetrics(UUID userId, Instant from, Instant to);
    Map<String, Object> getProjectSummary(UUID projectId);
    Map<String, Object> getOverdueTasks(UUID userId);
    Map<String, Object> getTeamWorkload(UUID teamId);
}
