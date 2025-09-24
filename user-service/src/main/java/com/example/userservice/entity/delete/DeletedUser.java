package com.example.userservice.entity.delete;

import com.example.shared_lib.LongBasid;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Table(name = "deleted_user")
@Data
@Entity
@EqualsAndHashCode(callSuper = true)
public class DeletedUser extends LongBasid {

    @Column(name="mobile")
    private String mobile;

    @Column(name="internal_token")
    private String internalToken;

    @Column(name="internal_code")
    private String internalCode;

    @Column(name="status")
    private String status;

    @Column(name="uid")
    private String uid;

    @Column(name = "expiration_time")
    private LocalDateTime expirationTime;
}
