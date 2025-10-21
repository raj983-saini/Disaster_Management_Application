package com.example.userservice.dtos.intent;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VerifyOtpRequest {
    private String code;
    
    @NotNull(message = "otp cannot be null")
    @Size(min = 4, max = 4, message = "otp should be 4 digit")
    @Pattern(regexp = "\\d{4}", message = "Otp must be numeric")
    private String otp;

}
