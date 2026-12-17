package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
public class EngineerService {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public EngineerService(EngineerRepository engineerRepository,
                           UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Transactional(readOnly = true)
    public List<EngineerResponse> getAll() {
        return engineerRepository.findAll().stream()
            .map(e -> new EngineerResponse(e.getId(), e.getFullName(), e.getTeam(),
                                           e.getMonthlyTokenLimit(), e.isActive()))
            .toList();
    }

    @Transactional(readOnly = true)
    public QuotaResponse getQuota(Long id) {
        Engineer e = engineerRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Engineer " + id + " not found"));

        YearMonth month = YearMonth.now();
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

        long consumed = usageLogRepository.sumConsumedTokens(id, start, end);
        long limit = e.getMonthlyTokenLimit();
        long remaining = Math.max(0, limit - consumed);
        double pct = limit == 0 ? 0 : Math.round(consumed * 1000.0 / limit) / 10.0;
        String status = pct >= 100 ? "Quota reached" : pct >= 80 ? "Near limit" : "Normal";

        return new QuotaResponse(id, e.getFullName(), consumed, limit, remaining, pct, status);
    }
}
