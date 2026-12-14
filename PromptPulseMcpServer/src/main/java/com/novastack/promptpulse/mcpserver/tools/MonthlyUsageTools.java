package com.novastack.promptpulse.mcpserver.tools;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;

@Component
public class MonthlyUsageTools {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public MonthlyUsageTools(EngineerRepository engineerRepository,
                             UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @McpTool(
        name = "getMonthlyUsage",
        description = "Get the real monthly token usage, quota, "
                + "remaining tokens and status for an engineer "
                + "from the PromptPulse database"
    )
    public String getMonthlyUsage(
            @McpToolParam(description = "Full name of the engineer", required = true)
            String engineerName) {

        Optional<Engineer> found = engineerRepository.findByFullNameIgnoreCase(engineerName.trim());
        if (found.isEmpty()) {
            return "No engineer named '" + engineerName + "' was found in the PromptPulse database.";
        }
        Engineer engineer = found.get();

        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime startOfNextMonth = startOfMonth.plusMonths(1);

        Long consumed = usageLogRepository.sumMonthlyTokens(engineer.getId(), startOfMonth, startOfNextMonth);
        Long quota = engineer.getMonthlyTokenLimit();
        Long remaining = Math.max(quota - consumed, 0);
        double percentage = consumed * 100.0 / quota;

        String status;
        if (percentage >= 100) {
            status = "Quota reached";
        } else if (percentage >= 80) {
            status = "Near limit";
        } else {
            status = "Normal";
        }

        return engineer.getFullName() + " has used " + consumed + " tokens this month"
                + " out of a quota of " + quota + " tokens ("
                + String.format("%.1f", percentage) + "%). "
                + "Remaining tokens: " + remaining + ". Status: " + status + ".";
    }
}