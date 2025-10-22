package com.example.userservice.controller.verification;

import com.example.shared_lib.dtos.ApiResponseDto;
import com.example.shared_lib.expections.CustomException;
import com.example.userservice.dtos.verification.NgoVerificationDto;
import com.example.userservice.entity.user.User;
import com.example.userservice.manager.verification.NgoVerificationManager;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ngo/verification")
@Slf4j
public class NgoVerificationController {
    
    private final NgoVerificationManager ngoVerificationManager;
    
    public NgoVerificationController(NgoVerificationManager ngoVerificationManager) {
        this.ngoVerificationManager = ngoVerificationManager;
    }
    
    @PostMapping("/submit")
    public ResponseEntity<ApiResponseDto> submitVerification(
            @RequestAttribute User user,
            @Valid @RequestBody NgoVerificationDto verificationDto) {
        try {
            var result = ngoVerificationManager.submitVerification(user.getId(), verificationDto);
            return ResponseEntity.ok(ApiResponseDto.success(result));
        } catch (CustomException e) {
            log.error("Error submitting NGO verification for auth: {}", user.getId(), e);
            return ResponseEntity.ok(ApiResponseDto.failed(e));
        } catch (Exception e) {
            log.error("Unexpected error submitting NGO verification for auth: {}", user.getId(), e);
            return ResponseEntity.ok(ApiResponseDto.failed(e));
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<ApiResponseDto> getVerificationStatus(@RequestAttribute User user) {
        try {
            var status = ngoVerificationManager.getVerificationStatus(user.getId());
            return ResponseEntity.ok(ApiResponseDto.success(status));
        } catch (CustomException e) {
            log.error("Error getting NGO verification status for auth: {}", user.getId(), e);
            return ResponseEntity.ok(ApiResponseDto.failed(e));
        } catch (Exception e) {
            log.error("Unexpected error getting NGO verification status for auth: {}", user.getId(), e);
            return ResponseEntity.ok(ApiResponseDto.failed(e));
        }
    }
    
    @GetMapping("/requirements")
    @Cacheable(value = "verification-requirements", key = "'ngo-requirements'")
    public ResponseEntity<ApiResponseDto> getVerificationRequirements() {
        try {
            log.debug("Building NGO verification requirements (not cached)");
            var requirements = buildVerificationRequirements();
            return ResponseEntity.ok(ApiResponseDto.success(requirements));
        } catch (Exception e) {
            log.error("Error getting NGO verification requirements", e);
            return ResponseEntity.ok(ApiResponseDto.failed(e));
        }
    }
    
    private Object buildVerificationRequirements() {
        return new VerificationRequirements(
                "NGO Verification Requirements",
                "To get verified as an NGO, please provide the following documents:",
                new String[]{
                        "NGO Registration Certificate (Required)",
                        "PAN Card (Required)", 
                        "Address Proof (Required)",
                        "Authorized Person ID Proof (Required)",
                        "12A Certificate (Optional but recommended)",
                        "80G Certificate (Optional but recommended)",
                        "FCRA Certificate (If applicable for foreign donations)"
                },
                new String[]{
                        "All documents should be clear and readable",
                        "Documents should be in PDF, JPG, or PNG format",
                        "File size should not exceed 5MB per document",
                        "Ensure all information matches across documents",
                        "Verification process may take 3-5 business days"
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