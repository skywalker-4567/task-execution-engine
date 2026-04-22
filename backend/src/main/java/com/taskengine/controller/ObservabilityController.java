package com.taskengine.controller;

import com.taskengine.dto.response.SystemStatsResponse;
import com.taskengine.service.ObservabilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class ObservabilityController {

    private final ObservabilityService observabilityService;

    public ObservabilityController(ObservabilityService observabilityService) {
        this.observabilityService = observabilityService;
    }

    @GetMapping("/stats")
    public ResponseEntity<SystemStatsResponse> getStats() {
        return ResponseEntity.ok(observabilityService.getSystemStats());
    }
}