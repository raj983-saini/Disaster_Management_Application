package com.example.userservice.entity.verification;

import com.example.shared_lib.LongBasid;
import com.example.userservice.enums.verification.VerificationStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Table(name = "ngo_verification")
@Data
@Entity
@EqualsAndHashCode(callSuper = true)
public class NgoVerification extends LongBasid {
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "ngo_name", nullable = false)
    private String ngoName;
    
    @Column(name = "registration_number")
    private String registrationNumber;
    
    @Column(name = "pan_number")
    private String panNumber;
    
    @Column(name = "pan_document_url")
    private String panDocumentUrl;
    
    @Column(name = "registration_certificate_url")
    private String registrationCertificateUrl;
    
    @Column(name = "certificate_12a_url")
    private String certificate12aUrl;
    
    @Column(name = "certificate_80g_url")
    private String certificate80gUrl;
    
    @Column(name = "fcra_certificate_url")
    private String fcraCertificateUrl;
    
    @Column(name = "address_proof_url")
    private String addressProofUrl;
    
    @Column(name = "authorized_person_name")
    private String authorizedPersonName;
    
    @Column(name = "authorized_person_id_url")
    private String authorizedPersonIdUrl;
    
    @Column(name = "contact_email")
    private String contactEmail;
    
    @Column(name = "contact_phone")
    private String contactPhone;
    
    @Column(name = "website_url")
    private String websiteUrl;
    
    @Column(name = "establishment_year")
    private Integer establishmentYear;
    
    @Column(name = "areas_of_work")
    private String areasOfWork;
    
    @Column(name = "previous_disaster_experience", columnDefinition = "TEXT")
    private String previousDisasterExperience;
    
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
    
    @Column(name = "is_active")
    private Boolean isActive = true;
}