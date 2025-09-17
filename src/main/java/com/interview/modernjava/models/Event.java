package com.interview.modernjava.models;

import java.time.LocalDateTime;

public sealed interface Event permits 
    Event.UserEvent,
    Event.SystemEvent,
    Event.SecurityEvent {
    
    String id();
    LocalDateTime timestamp();
    String description();
    
    record UserEvent(
        String id,
        LocalDateTime timestamp,
        String description,
        String userId,
        String action
    ) implements Event {}
    
    record SystemEvent(
        String id,
        LocalDateTime timestamp,
        String description,
        String component,
        EventSeverity severity
    ) implements Event {}
    
    record SecurityEvent(
        String id,
        LocalDateTime timestamp,
        String description,
        String ipAddress,
        SecurityEventType type,
        boolean blocked
    ) implements Event {}
    
    enum EventSeverity {
        INFO, WARNING, ERROR, CRITICAL
    }
    
    enum SecurityEventType {
        LOGIN_ATTEMPT, UNAUTHORIZED_ACCESS, SUSPICIOUS_ACTIVITY, RATE_LIMIT_EXCEEDED
    }
}