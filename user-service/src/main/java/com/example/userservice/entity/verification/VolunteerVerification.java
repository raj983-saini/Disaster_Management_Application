package com.example.userservice.entity.verification;

import com.example.shared_lib.LongBasid;
import com.example.userservice.enums.verification.VerificationStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Table(name = "volunteer_verification")
@Data
@Entity
@EqualsAndHashCode(callSuper = true)
public class VolunteerVerification extends LongBasid {
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "full_name", nullable = false)
    private String fullName;
    
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    
    @Column(name = "gender")
    private String gender;
    
    @Column(name = "pan_number")
    private String panNumber;
    
    @Column(name = "aadhaar_number")
    private String aadhaarNumber;
    
    @Column(name = "id_proof_type")
    private String idProofType; // PAN, AADHAAR, PASSPORT, DRIVING_LICENSE
    
    @Column(name = "id_proof_url")
    private String idProofUrl;
    
    @Column(name = "address_proof_url")
    private String addressProofUrl;
    
    @Column(name = "photo_url")
    private String photoUrl;
    
    @Column(name = "emergency_contact_name")
    private String emergencyContactName;
    
    @Column(name = "emergency_contact_phone")
    private String emergencyContactPhone;
    
    @Column(name = "emergency_contact_relation")
    private String emergencyContactRelation;
    
    @Column(name = "occupation")
    private String occupation;
    
    @Column(name = "skills", columnDefinition = "TEXT")
    private String skills; // JSON array of skills
    
    @Column(name = "previous_volunteer_experience", columnDefinition = "TEXT")
    private String previousVolunteerExperience;
    
    @Column(name = "disaster_response_training")
    private Boolean disasterResponseTraining = false;
    
    @Column(name = "training_certificates_url")
    private String trainingCertificatesUrl;
    
    @Column(name = "availability_hours")
    private String availabilityHours; // JSON object with availability
    
    @Column(name = "preferred_disaster_types")
    private String preferredDisasterTypes; // JSON array
    
    @Column(name = "transportation_available")
    private Boolean transportationAvailable = false;
    
    @Column(name = "willing_to_travel_distance")
    private Integer willingToTravelDistance; // in kilometers
    
    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    private VerificationStatus verificationStatus = VerificationStatus.NOT_SUBMITTED;
    
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
    
    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;
    
    @Column(name = "reviewed_by")
    private Long reviewedBy;
    
    @Column(name = "rejection_reason")
    private String rejectionReason;
    
    @Column(name = "admin_comments", columnDefinition = "TEXT")
    private String adminComments;
    
    @Column(name = "background_check_status")
    private String backgroundCheckStatus;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
}