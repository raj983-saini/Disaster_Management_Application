package com.example.shared_lib.constants;

public class AccessList {
    
    // User token endpoints
    public static final String[] USER_TOKEN_INCLUDE_ENDPOINTS = {
        "/api/auth/profile",
        "/api/auth/update",
        "/api/auth/update-role"
    };
    
    public static final String[] USER_TOKEN_EXCLUDE_ENDPOINTS = {
        "/api/auth/create",
        "/api/auth/verify-otp",
        "/api/auth/google-url",
        "/api/auth/google/callback",
        "/api/test/**",
        "/actuator/**"
    };
    
    // NGO token endpoints
    public static final String[] NGO_TOKEN_INCLUDE_ENDPOINTS = {
        "/api/ngo/**"
    };
    
    public static final String[] NGO_TOKEN_EXCLUDE_ENDPOINTS = {
        "/api/ngo/verification/requirements",
        "/api/test/**",
        "/actuator/**"
    };
    
    // Volunteer token endpoints
    public static final String[] VOLUNTEER_TOKEN_INCLUDE_ENDPOINTS = {
        "/api/volunteer/**"
    };
    
    public static final String[] VOLUNTEER_TOKEN_EXCLUDE_ENDPOINTS = {
        "/api/volunteer/verification/requirements",
        "/api/test/**",
        "/actuator/**"
    };
}