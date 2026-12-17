package com.novastack.promptpulse.repository;

import com.novastack.promptpulse.model.UsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface UsageLogRepository extends JpaRepository<UsageLog, Long> {

    // Consumed tokens = input + output, for one engineer, between two dates
    @Query("select coalesce(sum(u.inputTokens + u.outputTokens), 0) " +
           "from UsageLog u " +
           "where u.engineer.id = :engineerId " +
           "and u.usedAt >= :start and u.usedAt < :end")
    long sumConsumedTokens(@Param("engineerId") Long engineerId,
                           @Param("start") LocalDateTime start,
                           @Param("end") LocalDateTime end);

    // Used in Part 3 (avoids lazy-loading problems)
    @Query("select u from UsageLog u join fetch u.engineer join fetch u.model " +
           "order by u.usedAt desc")
    List<UsageLog> findAllWithDetails();
}