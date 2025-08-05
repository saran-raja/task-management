package com.example.taskmanagement.controller;

import com.example.taskmanagement.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/productivity")
    public ResponseEntity<Map<String, Object>> productivity(
            @RequestParam(value = "from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(value = "to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        String userId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(reportService.getProductivityMetrics(UUID.fromString(userId), from, to));
    }

    @GetMapping("/project-summary/{projectId}")
    public ResponseEntity<Map<String, Object>> projectSummary(@PathVariable UUID projectId) {
        return ResponseEntity.ok(reportService.getProjectSummary(projectId));
    }

    @GetMapping("/overdue-tasks")
    public ResponseEntity<Map<String, Object>> overdueTasks() {
        String userId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(reportService.getOverdueTasks(UUID.fromString(userId)));
    }

    @GetMapping("/team-workload/{teamId}")
    public ResponseEntity<Map<String, Object>> teamWorkload(@PathVariable UUID teamId) {
        return ResponseEntity.ok(reportService.getTeamWorkload(teamId));
    }
}
