package com.example.userservice.dtos.intent;

import com.example.userservice.enums.user.UserRole;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UserCreateDto {
    private Long userId;
        private String email;
        private String mobile;
        private String name;
        private UserRole role;
         private LocalDate dob;
         private String profileUrl;
}

