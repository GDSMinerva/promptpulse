package com.novastack.promptpulse.mcpserver.repository;

import com.novastack.promptpulse.mcpserver.model.UsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface UsageLogRepository extends JpaRepository<UsageLog, Long> {

    @Query("select coalesce(sum(u.inputTokens + u.outputTokens), 0) " +
           "from UsageLog u " +
           "where u.engineer.id = :engineerId " +
           "and u.usedAt >= :start and u.usedAt < :end")
    long sumConsumedTokens(@Param("engineerId") Long engineerId,
                           @Param("start") LocalDateTime start,
                           @Param("end") LocalDateTime end);
}