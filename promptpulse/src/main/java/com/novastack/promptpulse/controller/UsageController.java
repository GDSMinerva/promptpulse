package com.novastack.promptpulse.controller;

import com.novastack.promptpulse.dto.UsageRequest;
import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.service.UsageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usages")
public class UsageController {
    private final UsageService service;
    public UsageController(UsageService service) { this.service = service; }

    @GetMapping
    public List<UsageResponse> all() { return service.getAllUsages(); }

    @PostMapping
    public ResponseEntity<UsageResponse> create(@RequestBody UsageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.recordUsage(request));
    }
}
