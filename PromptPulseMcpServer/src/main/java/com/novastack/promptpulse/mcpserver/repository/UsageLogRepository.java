package com.novastack.promptpulse.mcpserver.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.novastack.promptpulse.mcpserver.model.UsageLog;

public interface UsageLogRepository extends JpaRepository<UsageLog, Long> {

    @Query("""
        SELECT COALESCE(SUM(u.inputTokens + u.outputTokens), 0)
        FROM UsageLog u
        WHERE u.engineer.id = :engineerId
        AND u.usedAt >= :startOfMonth
        AND u.usedAt < :startOfNextMonth
        """)
    Long sumMonthlyTokens(@Param("engineerId") Long engineerId,
                          @Param("startOfMonth") LocalDateTime startOfMonth,
                          @Param("startOfNextMonth") LocalDateTime startOfNextMonth);
}