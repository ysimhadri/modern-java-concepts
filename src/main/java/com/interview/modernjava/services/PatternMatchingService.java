package com.interview.modernjava.services;

import com.interview.modernjava.models.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PatternMatchingService {
    
    public String processEvent(Event event) {
        return switch (event) {
            case Event.UserEvent userEvent -> 
                String.format("User %s performed %s at %s", userEvent.userId(), userEvent.action(), userEvent.timestamp());
            
            case Event.SystemEvent systemEvent -> {
                if (systemEvent.severity() == Event.EventSeverity.CRITICAL) {
                    yield String.format("ALERT: Critical system event in %s! ID: %s", systemEvent.component(), systemEvent.id());
                } else if (systemEvent.severity() == Event.EventSeverity.ERROR) {
                    yield String.format("Error in %s: %s", systemEvent.component(), systemEvent.description());
                } else {
                    yield String.format("System event in %s", systemEvent.component());
                }
            }
            
            case Event.SecurityEvent secEvent -> {
                if (secEvent.blocked()) {
                    yield String.format("Blocked security threat from %s: %s", secEvent.ipAddress(), secEvent.type());
                } else {
                    yield String.format("Security event from %s: %s", secEvent.ipAddress(), secEvent.type());
                }
            }
        };
    }
    
    public String evaluateUserAccess(User user, String resource) {
        if (user.role() == UserRole.ADMIN) {
            return "Full access granted to " + resource;
        } else if (user.role() == UserRole.MODERATOR && user.hasPermission("WRITE")) {
            return "Write access granted to " + resource;
        } else if (user.isActive() && user.hasPermission("READ")) {
            return "Read access granted to " + resource;
        } else {
            return String.format("Access denied for user %s (ID: %d)", user.email(), user.id());
        }
    }
    
    public Object processValue(Object value) {
        return switch (value) {
            case null -> "null value";
            case String s when s.isEmpty() -> "empty string";
            case String s when s.length() > 100 -> s.substring(0, 100) + "...";
            case String s -> s.toUpperCase();
            case Integer i when i < 0 -> Math.abs(i);
            case Integer i when i > 1000 -> 1000;
            case Integer i -> i * 2;
            case List<?> list when list.isEmpty() -> "empty list";
            case List<?> list -> "list with " + list.size() + " elements";
            case Record r -> "Record: " + r.toString();
            default -> value.toString();
        };
    }
    
    public String handleComplexPattern(Object obj) {
        return switch (obj) {
            case User user -> {
                if (user.role() == UserRole.ADMIN) {
                    String fullName = user.firstName() + " " + user.lastName();
                    yield "Admin user: " + fullName + " (ID: " + user.id() + ")";
                } else {
                    yield "Regular user: " + user.email();
                }
            }
            
            case Event.SecurityEvent secEvent -> {
                if (secEvent.type() == Event.SecurityEventType.RATE_LIMIT_EXCEEDED && secEvent.blocked()) {
                    logSecurityEvent(secEvent.ipAddress(), secEvent.type());
                    yield "Rate limit exceeded and blocked for IP: " + secEvent.ipAddress();
                } else {
                    yield "Security event: " + secEvent.type();
                }
            }
            
            case Result.Success<?> success -> {
                System.out.println("Processing successful result: " + success.value());
                yield "Success: " + success.value();
            }
            
            case Result.Failure<?> failure -> {
                failure.exception().ifPresent(Throwable::printStackTrace);
                yield "Failure: " + failure.error();
            }
            
            default -> "Unknown pattern";
        };
    }
    
    private void logSecurityEvent(String ip, Event.SecurityEventType type) {
        System.out.printf("Security event logged: %s from IP %s at %s%n", 
            type, ip, LocalDateTime.now());
    }
    
    public Result<String> validateAndTransform(String input) {
        return switch (input) {
            case null -> Result.failure("Input cannot be null");
            case String s when s.isBlank() -> Result.failure("Input cannot be blank");
            case String s when s.length() < 3 -> Result.failure("Input too short");
            case String s when s.length() > 50 -> Result.failure("Input too long");
            case String s when !s.matches("[a-zA-Z0-9]+") -> Result.failure("Invalid characters");
            default -> Result.success(input.toLowerCase().trim());
        };
    }
}