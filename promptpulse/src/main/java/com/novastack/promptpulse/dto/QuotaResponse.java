package com.novastack.promptpulse.dto;

public record QuotaResponse(Long engineerId, String engineerName, long consumedTokens,
                            long monthlyLimit, long remainingTokens,
                            double usagePercentage, String status) {}
