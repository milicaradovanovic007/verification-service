package com.company.verification.verification_service.backend;

public record BackendCompanyDto(
        String cin,
        String name,
        String registrationDate,
        String address,
        boolean isActive
) {}
