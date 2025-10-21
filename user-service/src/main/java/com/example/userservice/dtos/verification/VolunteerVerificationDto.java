package com.example.userservice.dtos.verification;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class VolunteerVerificationDto {
    
    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;
    
    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
    
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Gender must be MALE, FEMALE, or OTHER")
    private String gender;
    
    @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", message = "Invalid PAN number format")
    private String panNumber;
    
    @Pattern(regexp = "^[0-9]{12}$", message = "Aadhaar number must be 12 digits")
    private String aadhaarNumber;
    
    @NotBlank(message = "ID proof type is required")
    @Pattern(regexp = "^(PAN|AADHAAR|PASSPORT|DRIVING_LICENSE)$", 
             message = "ID proof type must be PAN, AADHAAR, PASSPORT, or DRIVING_LICENSE")
    private String idProofType;
    
    @NotBlank(message = "ID proof document is required")
    @Pattern(regexp = "^https?://.*", message = "ID proof must be a valid URL")
    private String idProofUrl;
    
    @NotBlank(message = "Address proof is required")
    @Pattern(regexp = "^https?://.*", message = "Address proof must be a valid URL")
    private String addressProofUrl;
    
    @NotBlank(message = "Photo is required")
    @Pattern(regexp = "^https?://.*", message = "Photo must be a valid URL")
    private String photoUrl;
    
    @NotBlank(message = "Emergency contact name is required")
    @Size(min = 2, max = 100, message = "Emergency contact name must be between 2 and 100 characters")
    private String emergencyContactName;
    
    @NotBlank(message = "Emergency contact phone is required")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Please provide a valid phone number")
    private String emergencyContactPhone;
    
    @NotBlank(message = "Emergency contact relation is required")
    private String emergencyContactRelation;
    
    @Size(max = 100, message = "Occupation cannot exceed 100 characters")
    private String occupation;
    
    @Size(max = 1000, message = "Skills cannot exceed 1000 characters")
    private String skills; // JSON string of skills array
    
    @Size(max = 1000, message = "Previous volunteer experience cannot exceed 1000 characters")
    private String previousVolunteerExperience;
    
    private Boolean disasterResponseTraining = false;
    
    @Pattern(regexp = "^https?://.*", message = "Training certificates must be a valid URL")
    private String trainingCertificatesUrl;
    
    @Size(max = 500, message = "Availability hours cannot exceed 500 characters")
    private String availabilityHours; // JSON string
    
    @Size(max = 500, message = "Preferred disaster types cannot exceed 500 characters")
    private String preferredDisasterTypes; // JSON string
    
    private Boolean transportationAvailable = false;
    
    @Min(value = 0, message = "Travel distance cannot be negative")
    @Max(value = 1000, message = "Travel distance cannot exceed 1000 km")
    private Integer willingToTravelDistance;
}