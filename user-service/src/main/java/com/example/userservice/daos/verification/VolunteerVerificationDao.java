package com.example.userservice.daos.verification;

import com.example.userservice.entity.verification.VolunteerVerification;
import com.example.userservice.enums.verification.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VolunteerVerificationDao extends JpaRepository<VolunteerVerification, Long> {
    Optional<VolunteerVerification> findByUserId(Long userId);
    List<VolunteerVerification> findByVerificationStatus(VerificationStatus status);
    List<VolunteerVerification> findByVerificationStatusAndIsActive(VerificationStatus status, Boolean isActive);
    boolean existsByUserId(Long userId);
    boolean existsByPanNumber(String panNumber);
    boolean existsByAadhaarNumber(String aadhaarNumber);
}