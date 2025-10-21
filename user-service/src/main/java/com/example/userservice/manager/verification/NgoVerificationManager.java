package com.example.userservice.manager.verification;

import com.example.shared_lib.expections.CustomException;
import com.example.userservice.dtos.verification.NgoVerificationDto;
import com.example.userservice.entity.user.User;
import com.example.userservice.entity.verification.NgoVerification;
import com.example.userservice.enums.user.UserRole;
import com.example.userservice.enums.verification.VerificationStatus;
import com.example.userservice.service.auth.UserService;
import com.example.userservice.service.verification.NgoVerificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
@Slf4j
public class NgoVerificationManager {
    
    private final NgoVerificationService ngoVerificationService;
    private final UserService userService;
    
    public NgoVerificationManager(NgoVerificationService ngoVerificationService, UserService userService) {
        this.ngoVerificationService = ngoVerificationService;
        this.userService = userService;
    }
    
    public Map<String, Object> submitVerification(Long userId, NgoVerificationDto verificationDto) throws CustomException {
        // Validate auth exists and is NGO
        User user = userService.getUserByUserId(userId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "User not found"));
        
        if (user.getUserRole() != UserRole.NGO) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "User must be registered as NGO to submit verification");
        }
        
        // Check if already submitted
        if (ngoVerificationService.isAlreadySubmitted(userId)) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Verification already submitted for this auth");
        }
        
        // Check for duplicate PAN and registration numbers
        if (ngoVerificationService.isPanAlreadyUsed(verificationDto.getPanNumber())) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "PAN number already registered with another NGO");
        }
        
        if (ngoVerificationService.isRegistrationNumberAlreadyUsed(verificationDto.getRegistrationNumber())) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Registration number already used by another NGO");
        }
        
        // Create verification entity
        NgoVerification verification = mapDtoToEntity(userId, verificationDto);
        
        // Submit verification
        NgoVerification savedVerification = ngoVerificationService.submitVerification(verification);
        
        // Update auth verification status
        user.setVerificationStatus(VerificationStatus.PENDING);
        userService.saveUser(user);
        
        Map<String, Object> response = new HashMap<>();
        response.put("verification_id", savedVerification.getId());
        response.put("status", savedVerification.getVerificationStatus().name());
        response.put("message", "NGO verification submitted successfully. You will be notified once reviewed.");
        response.put("submitted_at", savedVerification.getSubmittedAt());
        
        log.info("NGO verification submitted successfully for auth: {}", userId);
        return response;
    }
    
    public Map<String, Object> getVerificationStatus(Long userId) throws CustomException {
        User user = userService.getUserByUserId(userId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "User not found"));
        
        Optional<NgoVerification> verificationOpt = ngoVerificationService.getVerificationByUserId(userId);
        
        Map<String, Object> response = new HashMap<>();
        
        if (verificationOpt.isPresent()) {
            NgoVerification verification = verificationOpt.get();
            response.put("verification_id", verification.getId());
            response.put("status", verification.getVerificationStatus().name());
            response.put("status_display", verification.getVerificationStatus().getDisplayName());
            response.put("submitted_at", verification.getSubmittedAt());
            response.put("reviewed_at", verification.getReviewedAt());
            response.put("rejection_reason", verification.getRejectionReason());
            response.put("admin_comments", verification.getAdminComments());
            
            // Add next steps based on status
            String nextSteps = getNextStepsMessage(verification.getVerificationStatus());
            response.put("next_steps", nextSteps);
        } else {
            response.put("status", "NOT_SUBMITTED");
            response.put("status_display", "Not Submitted");
            response.put("next_steps", "Submit your NGO verification documents to get verified");
        }
        
        response.put("user_role", user.getUserRole().name());
        response.put("is_verified", Boolean.TRUE.equals(user.getIsVerified()));
        
        return response;
    }
    
    private NgoVerification mapDtoToEntity(Long userId, NgoVerificationDto dto) {
        NgoVerification verification = new NgoVerification();
        verification.setUserId(userId);
        verification.setNgoName(dto.getNgoName());
        verification.setRegistrationNumber(dto.getRegistrationNumber());
        verification.setPanNumber(dto.getPanNumber());
        verification.setPanDocumentUrl(dto.getPanDocumentUrl());
        verification.setRegistrationCertificateUrl(dto.getRegistrationCertificateUrl());
        verification.setCertificate12aUrl(dto.getCertificate12aUrl());
        verification.setCertificate80gUrl(dto.getCertificate80gUrl());
        verification.setFcraCertificateUrl(dto.getFcraCertificateUrl());
        verification.setAddressProofUrl(dto.getAddressProofUrl());
        verification.setAuthorizedPersonName(dto.getAuthorizedPersonName());
        verification.setAuthorizedPersonIdUrl(dto.getAuthorizedPersonIdUrl());
        verification.setContactEmail(dto.getContactEmail());
        verification.setContactPhone(dto.getContactPhone());
        verification.setWebsiteUrl(dto.getWebsiteUrl());
        verification.setEstablishmentYear(dto.getEstablishmentYear());
        verification.setAreasOfWork(dto.getAreasOfWork());
        verification.setPreviousDisasterExperience(dto.getPreviousDisasterExperience());
        
        return verification;
    }
    
    private String getNextStepsMessage(VerificationStatus status) {
        return switch (status) {
            case PENDING -> "Your verification is under review. We will notify you once it's processed.";
            case UNDER_REVIEW -> "Our team is currently reviewing your documents. Please wait for the outcome.";
            case APPROVED -> "Congratulations! Your NGO is verified. You can now respond to disaster reports.";
            case REJECTED -> "Your verification was rejected. Please check the rejection reason and resubmit with correct documents.";
            case RESUBMISSION_REQUIRED -> "Additional documents are required. Please check admin comments and resubmit.";
            default -> "Please submit your verification documents.";
        };
    }
}