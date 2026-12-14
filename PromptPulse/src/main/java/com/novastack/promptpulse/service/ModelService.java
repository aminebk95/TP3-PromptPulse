package com.novastack.promptpulse.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.novastack.promptpulse.dto.ModelResponse;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.repository.LlmModelRepository;

@Service
public class ModelService {

    private final LlmModelRepository modelRepository;

    public ModelService(LlmModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    public List<ModelResponse> getAllModels() {
        List<ModelResponse> result = new ArrayList<>();
        for (LlmModel m : modelRepository.findAll()) {
            result.add(new ModelResponse(m.getId(), m.getProvider(),
                    m.getModelName(), m.isActive()));
        }
        return result;
    }
}