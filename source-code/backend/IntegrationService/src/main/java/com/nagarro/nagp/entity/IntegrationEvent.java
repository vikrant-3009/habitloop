package com.nagarro.nagp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "integration_events",
        schema = "integration_service",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_provider_external_event",
                        columnNames = {"provider", "external_event_id"}
                )
        }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IntegrationEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "integration_id", nullable = false)
    private UUID integrationId;

    @Column(nullable = false, length = 50)
    private String provider;

    @Column(name = "external_event_id", nullable = false)
    private String externalEventId;

    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    @Column(name = "activity_name", length = 150)
    private String activityName;

    @Column(name = "actual_value")
    private Integer actualValue;

    @Column(name = "activity_date")
    private LocalDate activityDate;

    @Column(nullable = false, length = 20)
    private String status = "RECEIVED";

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @PrePersist
    void onCreate() {
        receivedAt = Instant.now();
    }
}
