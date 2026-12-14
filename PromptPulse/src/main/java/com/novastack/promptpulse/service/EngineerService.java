package com.novastack.promptpulse.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;

@Service
public class EngineerService {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public EngineerService(EngineerRepository engineerRepository,
                           UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    public List<EngineerResponse> getAllEngineers() {
        List<EngineerResponse> result = new ArrayList<>();
        for (Engineer e : engineerRepository.findAll()) {
            result.add(new EngineerResponse(e.getId(), e.getFullName(), e.getTeam(),
                    e.getMonthlyTokenLimit(), e.isActive()));
        }
        return result;
    }

    public QuotaResponse getEngineerQuota(Long id) {
        Engineer engineer = engineerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Engineer not found: " + id));

        // Current calendar month: [1st day 00:00, 1st day of next month 00:00)
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime startOfNextMonth = startOfMonth.plusMonths(1);

        Long consumed = usageLogRepository.sumMonthlyTokens(id, startOfMonth, startOfNextMonth);
        Long limit = engineer.getMonthlyTokenLimit();
        Long remaining = Math.max(limit - consumed, 0);
        double percentage = consumed * 100.0 / limit;

        String status;
        if (percentage >= 100) {
            status = "Quota reached";
        } else if (percentage >= 80) {
            status = "Near limit";
        } else {
            status = "Normal";
        }

        return new QuotaResponse(engineer.getId(), engineer.getFullName(), limit,
                consumed, remaining, percentage, status);
    }
}