package com.example.userservice.controller.verification;

import com.example.shared_lib.dtos.ApiResponseDto;
import com.example.shared_lib.expections.CustomException;
import com.example.userservice.dtos.verification.VolunteerVerificationDto;
import com.example.userservice.entity.user.User;
import com.example.userservice.manager.verification.VolunteerVerificationManager;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/volunteer/verification")
@Slf4j
public class VolunteerVerificationController {
    
    private final VolunteerVerificationManager volunteerVerificationManager;
    
    public VolunteerVerificationController(VolunteerVerificationManager volunteerVerificationManager) {
        this.volunteerVerificationManager = volunteerVerificationManager;
    }
    
    @PostMapping("/submit")
    public ResponseEntity<ApiResponseDto> submitVerification(
            @RequestAttribute User user,
            @Valid @RequestBody VolunteerVerificationDto verificationDto) {
        try {
            var result = volunteerVerificationManager.submitVerification(user.getId(), verificationDto);
            return ResponseEntity.ok(ApiResponseDto.success(result));
        } catch (CustomException e) {
            log.error("Error submitting volunteer verification for auth: {}", user.getId(), e);
            return ResponseEntity.ok(ApiResponseDto.failed(e));
        } catch (Exception e) {
            log.error("Unexpected error submitting volunteer verification for auth: {}", user.getId(), e);
            return ResponseEntity.ok(ApiResponseDto.failed(e));
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<ApiResponseDto> getVerificationStatus(@RequestAttribute User user) {
        try {
            var status = volunteerVerificationManager.getVerificationStatus(user.getId());
            return ResponseEntity.ok(ApiResponseDto.success(status));
        } catch (CustomException e) {
            log.error("Error getting volunteer verification status for auth: {}", user.getId(), e);
            return ResponseEntity.ok(ApiResponseDto.failed(e));
        } catch (Exception e) {
            log.error("Unexpected error getting volunteer verification status for auth: {}", user.getId(), e);
            return ResponseEntity.ok(ApiResponseDto.failed(e));
        }
    }
    
    @GetMapping("/requirements")
    @Cacheable(value = "verification-requirements", key = "'volunteer-requirements'")
    public ResponseEntity<ApiResponseDto> getVerificationRequirements() {
        try {
            log.debug("Building volunteer verification requirements (not cached)");
            var requirements = buildVerificationRequirements();
            return ResponseEntity.ok(ApiResponseDto.success(requirements));
        } catch (Exception e) {
            log.error("Error getting volunteer verification requirements", e);
            return ResponseEntity.ok(ApiResponseDto.failed(e));
        }
    }
    
    private Object buildVerificationRequirements() {
        return new VerificationRequirements(
                "Volunteer Verification Requirements",
                "To get verified as a volunteer, please provide the following information and documents:",
                new String[]{
                        "Government ID Proof - PAN Card, Aadhaar, Passport, or Driving License (Required)",
                        "Address Proof (Required)",
                        "Recent Photograph (Required)",
                        "Emergency Contact Details (Required)",
                        "Skills and Experience Information",
                        "Training Certificates (If available)",
                        "Background Information"
                },
                new String[]{
                        "All documents should be clear and readable",
                        "Documents should be in PDF, JPG, or PNG format", 
                        "File size should not exceed 5MB per document",
                        "Provide accurate emergency contact information",
                        "Background verification may be conducted",
                        "Verification process may take 3-7 business days"
                }
        );
    }
    
    public record VerificationRequirements(
            String title,
            String description,
            String[] requiredDocuments,
            String[] guidelines
    ) {}
}