package com.example.userservice.service.verification;

import com.example.userservice.daos.verification.VolunteerVerificationDao;
import com.example.userservice.entity.verification.VolunteerVerification;
import com.example.userservice.enums.verification.VerificationStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class VolunteerVerificationService {
    
    private final VolunteerVerificationDao volunteerVerificationDao;
    
    public VolunteerVerificationService(VolunteerVerificationDao volunteerVerificationDao) {
        this.volunteerVerificationDao = volunteerVerificationDao;
    }
    
    public VolunteerVerification saveVerification(VolunteerVerification verification) {
        return volunteerVerificationDao.save(verification);
    }
    
    public Optional<VolunteerVerification> getVerificationByUserId(Long userId) {
        return volunteerVerificationDao.findByUserId(userId);
    }
    
    public List<VolunteerVerification> getVerificationsByStatus(VerificationStatus status) {
        return volunteerVerificationDao.findByVerificationStatus(status);
    }
    
    public List<VolunteerVerification> getPendingVerifications() {
        return volunteerVerificationDao.findByVerificationStatusAndIsActive(VerificationStatus.PENDING, true);
    }
    
    public boolean isAlreadySubmitted(Long userId) {
        return volunteerVerificationDao.existsByUserId(userId);
    }
    
    public boolean isPanAlreadyUsed(String panNumber) {
        return volunteerVerificationDao.existsByPanNumber(panNumber);
    }
    
    public boolean isAadhaarAlreadyUsed(String aadhaarNumber) {
        return volunteerVerificationDao.existsByAadhaarNumber(aadhaarNumber);
    }
    
    public VolunteerVerification submitVerification(VolunteerVerification verification) {
        verification.setVerificationStatus(VerificationStatus.PENDING);
        verification.setSubmittedAt(LocalDateTime.now());
        verification.setIsActive(true);
        
        log.info("Volunteer verification submitted for auth: {}", verification.getUserId());
        return volunteerVerificationDao.save(verification);
    }
    
    public VolunteerVerification approveVerification(Long verificationId, Long reviewerId, String comments) {
        Optional<VolunteerVerification> verificationOpt = volunteerVerificationDao.findById(verificationId);
        
        if (verificationOpt.isPresent()) {
            VolunteerVerification verification = verificationOpt.get();
            verification.setVerificationStatus(VerificationStatus.APPROVED);
            verification.setReviewedAt(LocalDateTime.now());
            verification.setReviewedBy(reviewerId);
            verification.setAdminComments(comments);
            
            log.info("Volunteer verification approved for auth: {} by reviewer: {}",
                    verification.getUserId(), reviewerId);
            return volunteerVerificationDao.save(verification);
        }
        
        throw new RuntimeException("Verification not found with id: " + verificationId);
    }
    
    public VolunteerVerification rejectVerification(Long verificationId, Long reviewerId, String reason, String comments) {
        Optional<VolunteerVerification> verificationOpt = volunteerVerificationDao.findById(verificationId);
        
        if (verificationOpt.isPresent()) {
            VolunteerVerification verification = verificationOpt.get();
            verification.setVerificationStatus(VerificationStatus.REJECTED);
            verification.setReviewedAt(LocalDateTime.now());
            verification.setReviewedBy(reviewerId);
            verification.setRejectionReason(reason);
            verification.setAdminComments(comments);
            
            log.info("Volunteer verification rejected for auth: {} by reviewer: {}",
                    verification.getUserId(), reviewerId);
            return volunteerVerificationDao.save(verification);
        }
        
        throw new RuntimeException("Verification not found with id: " + verificationId);
    }
}