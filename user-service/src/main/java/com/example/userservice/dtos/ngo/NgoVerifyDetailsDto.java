package com.example.userservice.dtos.ngo;

import lombok.Data;

@Data
public class NgoVerifyDetailsDto {
    private String idType;
    private String idNumber;
    private String idProofFileUrl;
    private String idProofFrontFileUrl;
    private String idProofBackFileUrl;
    private String ngoname;
    private String ngocertificate;
    private String ngocertificateNumber;
    private String experience;
    private String contactPersonName;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private String website;
}
