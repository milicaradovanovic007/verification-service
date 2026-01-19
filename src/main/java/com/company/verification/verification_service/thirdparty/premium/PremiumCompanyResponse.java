package com.company.verification.verification_service.thirdparty.premium;

import lombok.Builder;

@Builder
public record PremiumCompanyResponse(
        String companyIdentificationNumber,
        String companyName,
        String registrationDate,
        String companyFullAddress,
        boolean isActive
) {}
