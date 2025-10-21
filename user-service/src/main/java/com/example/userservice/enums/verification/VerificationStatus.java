package com.example.userservice.enums.verification;

public enum VerificationStatus {
    NOT_SUBMITTED("Not Submitted", "User has not submitted verification documents"),
    PENDING("Pending", "Documents submitted, awaiting review"),
    UNDER_REVIEW("Under Review", "Documents are being reviewed by admin"),
    APPROVED("Approved", "Verification completed successfully"),
    REJECTED("Rejected", "Verification rejected, resubmission required"),
    RESUBMISSION_REQUIRED("Resubmission Required", "Additional documents needed");
    
    private final String displayName;
    private final String description;
    
    VerificationStatus(String displayName, String description) {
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