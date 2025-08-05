package com.example.taskmanagement.repository;

import com.example.taskmanagement.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface TeamRepository extends JpaRepository<Team, UUID> {
    boolean existsByName(String name);
    org.springframework.data.domain.Page<Team> findByNameContainingIgnoreCase(String name, org.springframework.data.domain.Pageable pageable);
}
