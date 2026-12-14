package com.novastack.promptpulse.service;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.LlmModelRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;

@Service
public class UsageService {

    private final EngineerRepository engineerRepository;
    private final LlmModelRepository modelRepository;
    private final UsageLogRepository usageLogRepository;

    public UsageService(EngineerRepository engineerRepository,
                        LlmModelRepository modelRepository,
                        UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.modelRepository = modelRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Transactional
    public UsageLog recordUsage(Long engineerId, Long modelId,
                                Integer inputTokens, Integer outputTokens,
                                String purpose) {

        // 1. Check the values
        if (engineerId == null || modelId == null) {
            throw new IllegalArgumentException("engineerId and modelId are required.");
        }
        if (purpose == null || purpose.isBlank()) {
            throw new IllegalArgumentException("purpose is required.");
        }
        if (inputTokens == null || outputTokens == null
                || inputTokens < 0 || outputTokens < 0) {
            throw new IllegalArgumentException("Tokens must be positive or zero.");
        }

        // 2. Check that engineer and model exist and are active
        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new NoSuchElementException("Engineer not found: " + engineerId));
        LlmModel model = modelRepository.findById(modelId)
                .orElseThrow(() -> new NoSuchElementException("Model not found: " + modelId));

        if (!engineer.isActive()) {
            throw new IllegalArgumentException("Engineer is not active.");
        }
        if (!model.isActive()) {
            throw new IllegalArgumentException("Model is not active.");
        }

        // 3. Save
        UsageLog log = new UsageLog(engineer, model, inputTokens, outputTokens,
                                    purpose, LocalDateTime.now());
        return usageLogRepository.save(log);
        
    }
    public java.util.List<com.novastack.promptpulse.dto.UsageResponse> getAllUsages() {
        java.util.List<com.novastack.promptpulse.dto.UsageResponse> result = new java.util.ArrayList<>();
        for (UsageLog log : usageLogRepository.findAll()) {
            result.add(toResponse(log));
        }
        return result;
    }

    public com.novastack.promptpulse.dto.UsageResponse toResponse(UsageLog log) {
        return new com.novastack.promptpulse.dto.UsageResponse(
                log.getId(),
                log.getEngineer().getFullName(),
                log.getModel().getModelName(),
                log.getInputTokens(),
                log.getOutputTokens(),
                log.getPurpose(),
                log.getUsedAt());
    }
}