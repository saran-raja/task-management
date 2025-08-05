package com.example.taskmanagement.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "roles")
@lombok.Data
@lombok.Builder
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
public class Role {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name; // ADMIN, PROJECT_MANAGER, TEAM_MEMBER, GUEST


}
