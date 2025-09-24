package com.example.userservice.manager.ngo;

import com.example.userservice.dtos.ngo.NgoVerifyDetailsDto;
import com.example.userservice.entity.ngos.NgoVerifyDetails;
import com.example.userservice.entity.user.User;
import com.example.userservice.enums.auth.LoginStatusEnum;
import com.example.userservice.service.ngo.NgoService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

@Component
public class NgoManager {
   private final NgoService ngoService;

    public NgoManager(NgoService ngoService) {
        this.ngoService = ngoService;
    }
    @Transactional
    public NgoVerifyDetails saveOrUpdateNgoDetails(User user, NgoVerifyDetailsDto dto) {
        NgoVerifyDetails details = ngoService.getById(user.getId())
                .orElse(new NgoVerifyDetails());

        details.setUserId(user.getId());
        details.setIdType(dto.getIdType());
        details.setIdNumber(dto.getIdNumber());
        details.setIdProofFileUrl(dto.getIdProofFileUrl());
        details.setIdProofFrontFileUrl(dto.getIdProofFrontFileUrl());
        details.setIdProofBackFileUrl(dto.getIdProofBackFileUrl());
        details.setStatus(LoginStatusEnum.PENDING.name());
        ngoService.saveNgo(details);

        details.setNgoname(dto.getNgoname());
        details.setNgocertificate(dto.getNgocertificate());
        details.setNgocertificateNumber(dto.getNgocertificateNumber());
        details.setExperience(dto.getExperience());
        details.setStatus(LoginStatusEnum.PENDING.name());
        ngoService.saveNgo(details);

        details.setContactPersonName(dto.getContactPersonName());
        details.setContactEmail(dto.getContactEmail());
        details.setContactPhone(dto.getContactPhone());

        details.setAddress(dto.getAddress());
        details.setWebsite(dto.getWebsite());
        details.setStatus(LoginStatusEnum.PENDING.name());
        ngoService.saveNgo(details);

        // Update completion tracking fields
        details.setIsIdProofUploaded(details.getIdProofFileUrl() != null || details.getIdProofFrontFileUrl() != null);
        details.setIsCertificateUploaded(details.getNgocertificate() != null);
        details.setIsContactInfoFilled(details.getContactPersonName() != null && details.getContactEmail() != null);
        details.setIsAddressFilled(details.getAddress() != null);

        // Calculate completion percentage
        int complete = 0;
        if (details.getIsIdProofUploaded()) complete += 25;
        if (details.getIsCertificateUploaded()) complete += 25;
        if (details.getIsContactInfoFilled()) complete += 25;
        if (details.getIsAddressFilled()) complete += 25;

        details.setCompletionPercentage(complete);
        details.setStatus(LoginStatusEnum.PENDING.name());

        return ngoService.saveNgo(details);
    }

}
