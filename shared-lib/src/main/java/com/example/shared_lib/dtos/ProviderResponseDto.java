package com.example.shared_lib.dtos;

import lombok.Data;

import java.util.Map;

@Data
public class ProviderResponseDto {
    private Map<String, Object> res;
    private Map<String, Object> req;
    private String providerId;
    private String status;
}