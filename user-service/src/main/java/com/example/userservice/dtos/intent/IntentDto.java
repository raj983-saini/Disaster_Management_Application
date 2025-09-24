package com.example.userservice.dtos.intent;

import com.example.userservice.enums.auth.AuthProvider;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class IntentDto {

    @NotBlank(message = "Mobile number or email is required.")
    private String identifier;

    private String providerId;
    private String fullName;
    private String password;
    private String profilePicture;
    private AuthProvider authProvider;
}
