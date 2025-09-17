package com.interview.modernjava.models;

public enum UserRole {
    ADMIN("Administrator", 3),
    MODERATOR("Moderator", 2),
    USER("User", 1),
    GUEST("Guest", 0);
    
    private final String displayName;
    private final int level;
    
    UserRole(String displayName, int level) {
        this.displayName = displayName;
        this.level = level;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public int getLevel() {
        return level;
    }
    
    public boolean hasHigherPrivilegeThan(UserRole other) {
        return this.level > other.level;
    }
}