package com.example.userservice.entity.user;

import com.example.shared_lib.LongBasid;
import com.example.userservice.enums.auth.LoginStatusEnum;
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

    @Column(name = "is_blacklisted")
    private Boolean isBlacklisted = false;

}