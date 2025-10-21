package com.example.userservice.manager.verification;

import com.example.shared_lib.expections.CustomException;
import com.example.userservice.dtos.verification.VolunteerVerificationDto;
import com.example.userservice.entity.user.User;
import com.example.userservice.entity.verification.VolunteerVerification;
import com.example.userservice.enums.user.UserRole;
import com.example.userservice.enums.verification.VerificationStatus;
import com.example.userservice.service.auth.UserService;
import com.example.userservice.service.verification.VolunteerVerificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
@Slf4j
public class VolunteerVerificationManager {
    
    private final VolunteerVerificationService volunteerVerificationService;
    private final UserService userService;
    
    public VolunteerVerificationManager(VolunteerVerificationService volunteerVerificationService, UserService userService) {
        this.volunteerVerificationService = volunteerVerificationService;
        this.userService = userService;
    }
    
    public Map<String, Object> submitVerification(Long userId, VolunteerVerificationDto verificationDto) throws CustomException {
        // Validate auth exists and is volunteer
        User user = userService.getUserByUserId(userId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "User not found"));
        
        if (user.getUserRole() != UserRole.VOLUNTEER) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "User must be registered as Volunteer to submit verification");
        }
        
        // Check if already submitted
        if (volunteerVerificationService.isAlreadySubmitted(userId)) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Verification already submitted for this auth");
        }
        
        // Check for duplicate PAN and Aadhaar numbers
        if (verificationDto.getPanNumber() != null && volunteerVerificationService.isPanAlreadyUsed(verificationDto.getPanNumber())) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "PAN number already registered with another volunteer");
        }
        
        if (verificationDto.getAadhaarNumber() != null && volunteerVerificationService.isAadhaarAlreadyUsed(verificationDto.getAadhaarNumber())) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Aadhaar number already registered with another volunteer");
        }
        
        // Create verification entity
        VolunteerVerification verification = mapDtoToEntity(userId, verificationDto);
        
        // Submit verification
        VolunteerVerification savedVerification = volunteerVerificationService.submitVerification(verification);
        
        // Update auth verification status
        user.setVerificationStatus(VerificationStatus.PENDING);
        userService.saveUser(user);
        
        Map<String, Object> response = new HashMap<>();
        response.put("verification_id", savedVerification.getId());
        response.put("status", savedVerification.getVerificationStatus().name());
        response.put("message", "Volunteer verification submitted successfully. You will be notified once reviewed.");
        response.put("submitted_at", savedVerification.getSubmittedAt());
        
        log.info("Volunteer verification submitted successfully for auth: {}", userId);
        return response;
    }
    
    public Map<String, Object> getVerificationStatus(Long userId) throws CustomException {
        User user = userService.getUserByUserId(userId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "User not found"));
        
        Optional<VolunteerVerification> verificationOpt = volunteerVerificationService.getVerificationByUserId(userId);
        
        Map<String, Object> response = new HashMap<>();
        
        if (verificationOpt.isPresent()) {
            VolunteerVerification verification = verificationOpt.get();
            response.put("verification_id", verification.getId());
            response.put("status", verification.getVerificationStatus().name());
            response.put("status_display", verification.getVerificationStatus().getDisplayName());
            response.put("submitted_at", verification.getSubmittedAt());
            response.put("reviewed_at", verification.getReviewedAt());
            response.put("rejection_reason", verification.getRejectionReason());
            response.put("admin_comments", verification.getAdminComments());
            response.put("background_check_status", verification.getBackgroundCheckStatus());
            
            // Add next steps based on status
            String nextSteps = getNextStepsMessage(verification.getVerificationStatus());
            response.put("next_steps", nextSteps);
        } else {
            response.put("status", "NOT_SUBMITTED");
            response.put("status_display", "Not Submitted");
            response.put("next_steps", "Submit your volunteer verification documents to get verified");
        }
        
        response.put("user_role", user.getUserRole().name());
        response.put("is_verified", Boolean.TRUE.equals(user.getIsVerified()));
        
        return response;
    }
    
    private VolunteerVerification mapDtoToEntity(Long userId, VolunteerVerificationDto dto) {
        VolunteerVerification verification = new VolunteerVerification();
        verification.setUserId(userId);
        verification.setFullName(dto.getFullName());
        verification.setDateOfBirth(dto.getDateOfBirth());
        verification.setGender(dto.getGender());
        verification.setPanNumber(dto.getPanNumber());
        verification.setAadhaarNumber(dto.getAadhaarNumber());
        verification.setIdProofType(dto.getIdProofType());
        verification.setIdProofUrl(dto.getIdProofUrl());
        verification.setAddressProofUrl(dto.getAddressProofUrl());
        verification.setPhotoUrl(dto.getPhotoUrl());
        verification.setEmergencyContactName(dto.getEmergencyContactName());
        verification.setEmergencyContactPhone(dto.getEmergencyContactPhone());
        verification.setEmergencyContactRelation(dto.getEmergencyContactRelation());
        verification.setOccupation(dto.getOccupation());
        verification.setSkills(dto.getSkills());
        verification.setPreviousVolunteerExperience(dto.getPreviousVolunteerExperience());
        verification.setDisasterResponseTraining(dto.getDisasterResponseTraining());
        verification.setTrainingCertificatesUrl(dto.getTrainingCertificatesUrl());
        verification.setAvailabilityHours(dto.getAvailabilityHours());
        verification.setPreferredDisasterTypes(dto.getPreferredDisasterTypes());
        verification.setTransportationAvailable(dto.getTransportationAvailable());
        verification.setWillingToTravelDistance(dto.getWillingToTravelDistance());
        
        return verification;
    }
    
    private String getNextStepsMessage(VerificationStatus status) {
        return switch (status) {
            case PENDING -> "Your verification is under review. We will notify you once it's processed.";
            case UNDER_REVIEW -> "Our team is currently reviewing your documents and conducting background checks.";
            case APPROVED -> "Congratulations! You are verified as a volunteer. You can now respond to disaster reports.";
            case REJECTED -> "Your verification was rejected. Please check the rejection reason and resubmit with correct documents.";
            case RESUBMISSION_REQUIRED -> "Additional documents are required. Please check admin comments and resubmit.";
            default -> "Please submit your verification documents.";
        };
    }
}