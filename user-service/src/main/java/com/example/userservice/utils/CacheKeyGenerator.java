package com.example.userservice.utils;

import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

@Component
public class CacheKeyGenerator {
    
    private static final String USER_PREFIX = "user";
    private static final String AUTH_PREFIX = "auth";
    private static final String VERIFICATION_PREFIX = "verification";
    private static final String STATIC_PREFIX = "static";
    
    /**
     * Generate cache key for user profile
     */
    public String generateUserProfileKey(Long userId) {
        return String.format("%s:profile:%d", USER_PREFIX, userId);
    }
    
    /**
     * Generate cache key for user permissions
     */
    public String generateUserPermissionsKey(Long userId) {
        return String.format("%s:permissions:%d", USER_PREFIX, userId);
    }
    
    /**
     * Generate cache key for authentication token
     */
    public String generateAuthTokenKey(String token) {
        String hashedToken = DigestUtils.md5DigestAsHex(token.getBytes());
        return String.format("%s:token:%s", AUTH_PREFIX, hashedToken);
    }
    
    /**
     * Generate cache key for JWT validation
     */
    public String generateJwtValidationKey(String token) {
        String hashedToken = DigestUtils.md5DigestAsHex(token.getBytes());
        return String.format("%s:jwt:%s", AUTH_PREFIX, hashedToken);
    }
    
    /**
     * Generate cache key for verification status
     */
    public String generateVerificationStatusKey(Long userId, String verificationType) {
        return String.format("%s:status:%s:%d", VERIFICATION_PREFIX, verificationType, userId);
    }
    
    /**
     * Generate cache key for verification requirements
     */
    public String generateVerificationRequirementsKey(String verificationType) {
        return String.format("%s:requirements:%s", VERIFICATION_PREFIX, verificationType);
    }
    
    /**
     * Generate cache key for user roles
     */
    public String generateUserRoleKey(Long userId) {
        return String.format("%s:role:%d", USER_PREFIX, userId);
    }
    
    /**
     * Generate cache key for static data
     */
    public String generateStaticDataKey(String dataType) {
        return String.format("%s:data:%s", STATIC_PREFIX, dataType);
    }
    
    /**
     * Generate cache key for error messages
     */
    public String generateErrorMessageKey(String errorCode) {
        return String.format("%s:error:%s", STATIC_PREFIX, errorCode);
    }
    
    /**
     * Generate pattern for user-related cache eviction
     */
    public String generateUserPattern(Long userId) {
        return String.format("%s:*:%d", USER_PREFIX, userId);
    }
    
    /**
     * Generate pattern for verification-related cache eviction
     */
    public String generateVerificationPattern(Long userId) {
        return String.format("%s:*:%d", VERIFICATION_PREFIX, userId);
    }
}