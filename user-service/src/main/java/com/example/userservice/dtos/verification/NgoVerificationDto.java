package com.example.userservice.dtos.verification;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class NgoVerificationDto {
    
    @NotBlank(message = "NGO name is required")
    @Size(min = 2, max = 200, message = "NGO name must be between 2 and 200 characters")
    private String ngoName;
    
    @NotBlank(message = "Registration number is required")
    private String registrationNumber;
    
    @NotBlank(message = "PAN number is required")
    @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", message = "Invalid PAN number format")
    private String panNumber;
    
    @NotBlank(message = "PAN document is required")
    @Pattern(regexp = "^https?://.*", message = "PAN document must be a valid URL")
    private String panDocumentUrl;
    
    @NotBlank(message = "Registration certificate is required")
    @Pattern(regexp = "^https?://.*", message = "Registration certificate must be a valid URL")
    private String registrationCertificateUrl;
    
    @Pattern(regexp = "^https?://.*", message = "12A certificate must be a valid URL")
    private String certificate12aUrl;
    
    @Pattern(regexp = "^https?://.*", message = "80G certificate must be a valid URL")
    private String certificate80gUrl;
    
    @Pattern(regexp = "^https?://.*", message = "FCRA certificate must be a valid URL")
    private String fcraCertificateUrl;
    
    @NotBlank(message = "Address proof is required")
    @Pattern(regexp = "^https?://.*", message = "Address proof must be a valid URL")
    private String addressProofUrl;
    
    @NotBlank(message = "Authorized person name is required")
    @Size(min = 2, max = 100, message = "Authorized person name must be between 2 and 100 characters")
    private String authorizedPersonName;
    
    @NotBlank(message = "Authorized person ID is required")
    @Pattern(regexp = "^https?://.*", message = "Authorized person ID must be a valid URL")
    private String authorizedPersonIdUrl;
    
    @NotBlank(message = "Contact email is required")
    @Email(message = "Please provide a valid email address")
    private String contactEmail;
    
    @NotBlank(message = "Contact phone is required")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Please provide a valid phone number")
    private String contactPhone;
    
    @Pattern(regexp = "^https?://.*", message = "Website must be a valid URL")
    private String websiteUrl;
    
    @Min(value = 1900, message = "Establishment year must be after 1900")
    @Max(value = 2024, message = "Establishment year cannot be in the future")
    private Integer establishmentYear;
    
    @NotBlank(message = "Areas of work is required")
    @Size(max = 500, message = "Areas of work cannot exceed 500 characters")
    private String areasOfWork;
    
    @Size(max = 1000, message = "Previous disaster experience cannot exceed 1000 characters")
    private String previousDisasterExperience;
}