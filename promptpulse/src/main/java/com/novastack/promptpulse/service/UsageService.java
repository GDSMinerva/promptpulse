package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.UsageRequest;
import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.LlmModelRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsageService {

    private final UsageLogRepository usageLogRepository;
    private final EngineerRepository engineerRepository;
    private final LlmModelRepository modelRepository;

    public UsageService(UsageLogRepository usageLogRepository,
                        EngineerRepository engineerRepository,
                        LlmModelRepository modelRepository) {
        this.usageLogRepository = usageLogRepository;
        this.engineerRepository = engineerRepository;
        this.modelRepository = modelRepository;
    }

    @Transactional
    public UsageResponse recordUsage(UsageRequest req) {
        if (req.engineerId() == null || req.modelId() == null
                || req.inputTokens() == null || req.outputTokens() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "engineerId, modelId, inputTokens and outputTokens are required");
        }
        if (req.inputTokens() < 0 || req.outputTokens() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Token quantities must not be negative");
        }
        Engineer engineer = engineerRepository.findById(req.engineerId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Engineer " + req.engineerId() + " not found"));
        LlmModel model = modelRepository.findById(req.modelId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Model " + req.modelId() + " not found"));

        if (!engineer.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Engineer is not active");
        }
        if (!model.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Model is not active");
        }

        UsageLog saved = usageLogRepository.save(new UsageLog(engineer, model,
            req.inputTokens(), req.outputTokens(), req.purpose(), LocalDateTime.now()));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UsageResponse> getAllUsages() {
        return usageLogRepository.findAllWithDetails().stream()
            .map(this::toResponse).toList();
    }

    private UsageResponse toResponse(UsageLog u) {
        return new UsageResponse(u.getId(), u.getEngineer().getFullName(),
            u.getModel().getModelName(), u.getInputTokens(), u.getOutputTokens(),
            u.getPurpose(), u.getUsedAt());
    }
}