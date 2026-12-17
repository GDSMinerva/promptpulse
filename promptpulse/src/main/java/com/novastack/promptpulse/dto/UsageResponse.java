package com.novastack.promptpulse.dto;

import java.time.LocalDateTime;

public record UsageResponse(Long id, String engineerName, String modelName,
                            long inputTokens, long outputTokens,
                            String purpose, LocalDateTime usedAt) {}
