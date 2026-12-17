package com.novastack.promptpulse.dto;

public record EngineerResponse(Long id, String fullName, String team,
                               long monthlyTokenLimit, boolean active) {}
