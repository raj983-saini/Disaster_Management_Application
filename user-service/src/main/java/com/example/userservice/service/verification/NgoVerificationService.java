package com.example.userservice.service.verification;

import com.example.userservice.daos.verification.NgoVerificationDao;
import com.example.userservice.entity.verification.NgoVerification;
import com.example.userservice.enums.verification.VerificationStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class NgoVerificationService {
    
    private final NgoVerificationDao ngoVerificationDao;
    
    public NgoVerificationService(NgoVerificationDao ngoVerificationDao) {
        this.ngoVerificationDao = ngoVerificationDao;
    }
    
    public NgoVerification saveVerification(NgoVerification verification) {
        return ngoVerificationDao.save(verification);
    }
    
    public Optional<NgoVerification> getVerificationByUserId(Long userId) {
        return ngoVerificationDao.findByUserId(userId);
    }
    
    public List<NgoVerification> getVerificationsByStatus(VerificationStatus status) {
        return ngoVerificationDao.findByVerificationStatus(status);
    }
    
    public List<NgoVerification> getPendingVerifications() {
        return ngoVerificationDao.findByVerificationStatusAndIsActive(VerificationStatus.PENDING, true);
    }
    
    public boolean isAlreadySubmitted(Long userId) {
        return ngoVerificationDao.existsByUserId(userId);
    }
    
    public boolean isPanAlreadyUsed(String panNumber) {
        return ngoVerificationDao.existsByPanNumber(panNumber);
    }
    
    public boolean isRegistrationNumberAlreadyUsed(String registrationNumber) {
        return ngoVerificationDao.existsByRegistrationNumber(registrationNumber);
    }
    
    public NgoVerification submitVerification(NgoVerification verification) {
        verification.setVerificationStatus(VerificationStatus.PENDING);
        verification.setSubmittedAt(LocalDateTime.now());
        verification.setIsActive(true);
        
        log.info("NGO verification submitted for auth: {}", verification.getUserId());
        return ngoVerificationDao.save(verification);
    }
    
    public NgoVerification approveVerification(Long verificationId, Long reviewerId, String comments) {
        Optional<NgoVerification> verificationOpt = ngoVerificationDao.findById(verificationId);
        
        if (verificationOpt.isPresent()) {
            NgoVerification verification = verificationOpt.get();
            verification.setVerificationStatus(VerificationStatus.APPROVED);
            verification.setReviewedAt(LocalDateTime.now());
            verification.setReviewedBy(reviewerId);
            verification.setAdminComments(comments);
            
            log.info("NGO verification approved for auth: {} by reviewer: {}",
                    verification.getUserId(), reviewerId);
            return ngoVerificationDao.save(verification);
        }
        
        throw new RuntimeException("Verification not found with id: " + verificationId);
    }
    
    public NgoVerification rejectVerification(Long verificationId, Long reviewerId, String reason, String comments) {
        Optional<NgoVerification> verificationOpt = ngoVerificationDao.findById(verificationId);
        
        if (verificationOpt.isPresent()) {
            NgoVerification verification = verificationOpt.get();
            verification.setVerificationStatus(VerificationStatus.REJECTED);
            verification.setReviewedAt(LocalDateTime.now());
            verification.setReviewedBy(reviewerId);
            verification.setRejectionReason(reason);
            verification.setAdminComments(comments);
            
            log.info("NGO verification rejected for auth: {} by reviewer: {}",
                    verification.getUserId(), reviewerId);
            return ngoVerificationDao.save(verification);
        }
        
        throw new RuntimeException("Verification not found with id: " + verificationId);
    }
}