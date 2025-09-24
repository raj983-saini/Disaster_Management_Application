package com.example.userservice.entity.ngos;

import com.example.shared_lib.LongBasid;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EqualsAndHashCode(callSuper = true)
@Data
@Table(name = "ngo_verify_details")
public class NgoVerifyDetails extends LongBasid {

    @Column(name = "user_id")
    private Long userId;

    // Identity Proof
    @Column(name = "id_type")
    private String idType;

    @Column(name = "id_number")
    private String idNumber;

    @Column(name = "id_proof_file_url")
    private String idProofFileUrl;

    @Column(name = "id_proof_front_file_url")
    private String idProofFrontFileUrl;

    @Column(name = "id_proof_back_file_url")
    private String idProofBackFileUrl;

    // NGO Certificate
    @Column(name = "ngo_name")
    private String ngoname;

    @Column(name = "ngo_certificate")
    private String ngocertificate;

    @Column(name = "ngo_certificate_number")
    private String ngocertificateNumber;

    @Column(name = "experience")
    private String experience;

    // Contact Details
    @Column(name = "contact_person_name")
    private String contactPersonName;

    @Column(name = "contact_email")
    private String contactEmail;

    @Column(name = "contact_phone")
    private String contactPhone;

    @Column(name = "address", length = 1000)
    private String address;

    @Column(name = "website")
    private String website;

    // Verification Status
    @Column(name = "status")
    private String status;

    @Column(name = "remarks")
    private String remarks;

    @Column(name = "completion_percentage")
    private Integer completionPercentage = 0;

    @Column(name = "is_id_proof_uploaded")
    private Boolean isIdProofUploaded = false;

    @Column(name = "is_certificate_uploaded")
    private Boolean isCertificateUploaded = false;

    @Column(name = "is_contact_info_filled")
    private Boolean isContactInfoFilled = false;

    @Column(name = "is_address_filled")
    private Boolean isAddressFilled = false;
}
