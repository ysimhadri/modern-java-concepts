package com.interview.modernjava.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
public class HealthController {
    
    @GetMapping("/actuator/health")
    public Map<String, Object> health() {
        return Map.of(
            "status", "UP",
            "timestamp", LocalDateTime.now().toString(),
            "service", "modern-java-concepts",
            "version", "1.0.0"
        );
    }
    
    @GetMapping("/actuator/info")
    public Map<String, Object> info() {
        return Map.of(
            "app", Map.of(
                "name", "Modern Java Concepts",
                "description", "Spring Boot application demonstrating modern Java features",
                "version", "1.0.0",
                "java", System.getProperty("java.version"),
                "features", Map.of(
                    "virtualThreads", true,
                    "patternMatching", true,
                    "records", true,
                    "sealedClasses", true,
                    "rateLimiting", true,
                    "reactive", true
                )
            )
        );
    }
}