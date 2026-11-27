package com.nagarro.nagp.repository;

import com.nagarro.nagp.entity.Habit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HabitRepository extends JpaRepository<Habit, UUID> {

    List<Habit> findAllByTenantIdAndUserIdOrderByCreatedAtDesc(
            UUID tenantId,
            UUID userId
    );

    Optional<Habit> findByHabitIdAndTenantIdAndUserId(
            UUID habitId,
            UUID tenantId,
            UUID userId
    );

    long countByTenantIdAndUserIdAndStatus(
            UUID tenantId,
            UUID userId,
            String status
    );
}
