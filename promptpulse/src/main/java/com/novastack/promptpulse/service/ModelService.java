package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.ModelResponse;
import com.novastack.promptpulse.repository.LlmModelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ModelService {

    private final LlmModelRepository repo;

    public ModelService(LlmModelRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<ModelResponse> getAll() {
        return repo.findAll().stream()
            .map(m -> new ModelResponse(m.getId(), m.getProvider(), m.getModelName(), m.isActive()))
            .toList();
    }
}
