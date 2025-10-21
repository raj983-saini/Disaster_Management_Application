package com.example.shared_lib.constants;

import java.util.List;

public class AccessList {
    public static final List<String> USER_TOKEN_EXCLUDE_ENDPOINTS = List.of("/api/auth/**", "/healthCheck",
            "/v1/upi/callback", "/v1/external/**");
    public static final List<String> USER_TOKEN_INCLUDE_ENDPOINTS = List.of("/v1/auth/**");
    public static final List<String> NGO_TOKEN_EXCLUDE_ENDPOINTS = List.of("/api/ngo/**");
    public static final List<String> NGO_TOKEN_INCLUDE_ENDPOINTS = List.of("/v1/ngo/**");
    public static final List<String> VOLUNTEER_TOKEN_EXCLUDE_ENDPOINTS = List.of("/api/ngo/**");
    public static final List<String> VOLUNTEER_TOKEN_INCLUDE_ENDPOINTS = List.of("/v1/ngo/**");
}
