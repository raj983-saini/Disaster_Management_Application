package com.example.userservice.dtos.delete;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VerifyDeleteDto {
    private String code;
    @NotNull(message = "otp cannot be null")
    @Size(min = 4 , max = 4 , message = "otp should be 4 dight")
    @Pattern(regexp = "\\d4" ,message = "Otp must be numeric")
    private String otp;
}
