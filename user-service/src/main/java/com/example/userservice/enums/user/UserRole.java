package com.example.userservice.enums.user;

public enum UserRole {
    VICTIM("Victim", "Regular auth who can report disasters and seek help"),
    NGO("NGO", "Non-governmental organization providing disaster relief"),
    VOLUNTEER("Volunteer", "Individual volunteer helping in disaster response"),
    ADMIN("Admin", "System administrator");
    
    private final String displayName;
    private final String description;
    
    UserRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
}