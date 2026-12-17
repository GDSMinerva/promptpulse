package com.novastack.promptpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.novastack.promptpulse.model.LlmModel;

public interface LlmModelRepository extends JpaRepository<LlmModel, Long> { }
