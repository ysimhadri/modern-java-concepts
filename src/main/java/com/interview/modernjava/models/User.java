package com.interview.modernjava.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.List;

public record User(
    @Positive Long id,
    @NotBlank String firstName,
    @NotBlank String lastName,
    @Email String email,
    UserRole role,
    List<String> permissions,
    LocalDateTime createdAt,
    LocalDateTime lastLoginAt
) {
    
    public User {
        if (permissions == null) {
            permissions = List.of();
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
    
    public String fullName() {
        return firstName + " " + lastName;
    }
    
    public boolean hasPermission(String permission) {
        return permissions.contains(permission);
    }
    
    public boolean isActive() {
        return lastLoginAt != null && 
               lastLoginAt.isAfter(LocalDateTime.now().minusDays(30));
    }
    
    public static User createNewUser(String firstName, String lastName, String email) {
        return new User(
            null,
            firstName,
            lastName,
            email,
            UserRole.USER,
            List.of("READ"),
            LocalDateTime.now(),
            null
        );
    }
}