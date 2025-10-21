package com.example.userservice.daos.verification;

import com.example.userservice.entity.verification.NgoVerification;
import com.example.userservice.enums.verification.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NgoVerificationDao extends JpaRepository<NgoVerification, Long> {
    Optional<NgoVerification> findByUserId(Long userId);
    List<NgoVerification> findByVerificationStatus(VerificationStatus status);
    List<NgoVerification> findByVerificationStatusAndIsActive(VerificationStatus status, Boolean isActive);
    boolean existsByUserId(Long userId);
    boolean existsByPanNumber(String panNumber);
    boolean existsByRegistrationNumber(String registrationNumber);
}