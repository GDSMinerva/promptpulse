package com.novastack.promptpulse.mcpserver.repository;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EngineerRepository extends JpaRepository<Engineer, Long> {

    @Query("select e from Engineer e where lower(e.fullName) = lower(:name)")
    Optional<Engineer> findByName(@Param("name") String name);
}