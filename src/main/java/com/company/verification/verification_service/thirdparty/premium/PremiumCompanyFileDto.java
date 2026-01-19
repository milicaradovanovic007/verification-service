package com.company.verification.verification_service.thirdparty.premium;

public record PremiumCompanyFileDto(
        String companyIdentificationNumber,
        String companyName,
        String registrationDate,
        String fullAddress,
        boolean isActive
) {
}
