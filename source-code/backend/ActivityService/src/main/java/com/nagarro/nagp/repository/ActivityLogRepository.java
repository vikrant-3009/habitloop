package com.nagarro.nagp.repository;

import com.nagarro.nagp.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, UUID> {

    List<ActivityLog> findAllByTenantIdAndUserIdOrderByActivityDateDesc(
            UUID tenantId,
            UUID userId
    );

    List<ActivityLog> findAllByTenantIdAndUserIdAndHabitIdOrderByActivityDateDesc(
            UUID tenantId,
            UUID userId,
            UUID habitId
    );

    Optional<ActivityLog> findByLogIdAndTenantIdAndUserId(
            UUID logId,
            UUID tenantId,
            UUID userId
    );

    List<ActivityLog> findAllByTenantIdAndUserIdAndActivityDate(
            UUID tenantId,
            UUID userId,
            LocalDate activityDate
    );

    List<ActivityLog> findAllByTenantIdAndUserIdAndActivityDateBetween(
            UUID tenantId,
            UUID userId,
            LocalDate startDate,
            LocalDate endDate
    );
}
