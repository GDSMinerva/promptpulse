package com.novastack.promptpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.novastack.promptpulse.model.Engineer;

public interface EngineerRepository extends JpaRepository<Engineer, Long> { }
