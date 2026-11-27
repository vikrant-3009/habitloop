package com.nagarro.nagp.repository;

import com.nagarro.nagp.entity.DailyActivityAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DailyActivityAnalyticsRepository extends JpaRepository<DailyActivityAnalytics, UUID> {

    Optional<DailyActivityAnalytics>
    findByTenantIdAndUserIdAndHabitIdAndActivityDate(
            UUID tenantId,
            UUID userId,
            UUID habitId,
            LocalDate activityDate
    );

    List<DailyActivityAnalytics>
    findAllByTenantIdAndUserIdAndActivityDateBetweenOrderByActivityDateAsc(
            UUID tenantId,
            UUID userId,
            LocalDate startDate,
            LocalDate endDate
    );

    @Modifying
    @Query(value = """
        INSERT INTO analytics_service.daily_activity_analytics
        (
            analytics_id,
            tenant_id,
            user_id,
            habit_id,
            activity_date,
            total_value,
            activity_count,
            updated_at
        )
        VALUES
        (
            gen_random_uuid(),
            :tenantId,
            :userId,
            :habitId,
            :activityDate,
            :actualValue,
            1,
            CURRENT_TIMESTAMP
        )
        ON CONFLICT (tenant_id, user_id, habit_id, activity_date)
        DO UPDATE SET
            total_value =
                analytics_service.daily_activity_analytics.total_value
                + EXCLUDED.total_value,
            activity_count =
                analytics_service.daily_activity_analytics.activity_count + 1,
            updated_at = CURRENT_TIMESTAMP
        """, nativeQuery = true)
    int updateDailyAggregate(
            @Param("tenantId") UUID tenantId,
            @Param("userId") UUID userId,
            @Param("habitId") UUID habitId,
            @Param("activityDate") LocalDate activityDate,
            @Param("actualValue") Integer actualValue
    );

    List<DailyActivityAnalytics>
    findAllByTenantIdAndUserIdOrderByActivityDateDesc(
            UUID tenantId,
            UUID userId
    );
}
