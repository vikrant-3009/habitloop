package com.nagarro.nagp.repository;

import com.nagarro.nagp.entity.ProcessedActivityEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProcessedActivityEventRepository extends JpaRepository<ProcessedActivityEvent, UUID> {

    @Modifying
    @Query(value = """
        INSERT INTO analytics_service.processed_activity_events
            (activity_log_id)
        VALUES (:activityLogId)
        ON CONFLICT (activity_log_id) DO NOTHING
        """, nativeQuery = true)
    int markAsProcessed(@Param("activityLogId") UUID activityLogId);
}
