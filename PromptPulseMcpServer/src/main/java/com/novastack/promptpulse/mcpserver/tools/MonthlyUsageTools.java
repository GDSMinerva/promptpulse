package com.novastack.promptpulse.mcpserver.tools;   // keep the starter's package

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
// + the @McpTool and @McpToolParam imports from the starter

import java.time.YearMonth;

@Component
public class MonthlyUsageTools {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public MonthlyUsageTools(EngineerRepository engineerRepository,
                             UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    public record MonthlyUsage(String engineer, long consumedTokens, long monthlyQuota,
                               long remainingTokens, double usagePercentage, String status) {}

    @McpTool(name = "getMonthlyUsage",
             description = "Returns the current month's token consumption, quota, remaining tokens and status for an engineer")
    @Transactional(readOnly = true)
    public MonthlyUsage getMonthlyUsage(
            @McpToolParam(description = "Full name of the engineer, e.g. Nour Ben Salem",
                          required = true) String fullName) {

        Engineer e = engineerRepository.findByName(fullName.trim())
            .orElseThrow(() -> new IllegalArgumentException("Engineer not found: " + fullName));

        YearMonth month = YearMonth.now();
        long consumed = usageLogRepository.sumConsumedTokens(e.getId(),
            month.atDay(1).atStartOfDay(),
            month.plusMonths(1).atDay(1).atStartOfDay());

        long quota = e.getMonthlyTokenLimit();
        double pct = quota == 0 ? 0 : Math.round(consumed * 1000.0 / quota) / 10.0;
        String status = pct >= 100 ? "Quota reached" : pct >= 80 ? "Near limit" : "Normal";

        return new MonthlyUsage(e.getFullName(), consumed, quota,
                                Math.max(0, quota - consumed), pct, status);
    }
}