package com.example.taskmanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "projects")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Project {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private Status status;

    private Instant startDate;
    private Instant endDate;

    @Column(nullable = false)
    private UUID owner;

    @ElementCollection
    private Set<UUID> team;

    private Instant createdAt;
    private Instant updatedAt;

    public enum Status { PLANNED, ACTIVE, COMPLETED, ON_HOLD, CANCELLED }
}
