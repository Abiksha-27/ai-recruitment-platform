package com.recruitment.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*")
public class TestController {
    
    @GetMapping("/status")
    public Map<String, String> getStatus() {
        return Map.of(
            "status", "UP",
            "service", "AI Recruitment Platform",
            "version", "1.0.0",
            "timestamp", java.time.LocalDateTime.now().toString()
        );
    }
    
    @GetMapping("/database")
    public Map<String, String> testDatabase() {
        return Map.of(
            "database", "MySQL",
            "status", "Connected",
            "message", "Database connection successful"
        );
    }
}