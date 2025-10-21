package com.example.userservice.entity.user;

import com.example.shared_lib.LongBasid;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Table(name = "users")
@Data
@Entity
@EqualsAndHashCode(callSuper = true)
public class User extends LongBasid {
    @Column(name = "email")
    private String email;

    @Column(name = "uid")
    private String uid;

    @Column(name = "mobile")
    private String mobile;

    @Column(name ="password")
    private  String password;

    @Column(name = "name")
    private String name;

    @Column(name = "status")
    private String status;

    @Column(name = "is_NGO")
    private boolean isNGO;

    @Column(name = "is_deleted")
    private Boolean isDeleted;

    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "profile_url")
    private String profileUrl;

    @Column(name = "role")
    private Long role;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role")
    private com.example.userservice.enums.user.UserRole userRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    private com.example.userservice.enums.verification.VerificationStatus verificationStatus = com.example.userservice.enums.verification.VerificationStatus.NOT_SUBMITTED;

    @Column(name = "is_verified")
    private Boolean isVerified = false;

    @Column(name = "is_blacklisted")
    private Boolean isBlacklisted = false;

}