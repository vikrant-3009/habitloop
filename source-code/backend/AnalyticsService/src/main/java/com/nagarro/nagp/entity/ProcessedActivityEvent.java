package com.nagarro.nagp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "processed_activity_events",
        schema = "analytics_service"
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedActivityEvent {

    @Id
    @Column(name = "activity_log_id")
    private UUID activityLogId;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;
}
