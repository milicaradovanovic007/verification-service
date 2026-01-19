package com.company.verification.verification_service.thirdparty;

import lombok.Builder;

import java.time.LocalDate;

@Builder
public record Company(
        String cin,
        String name,
        LocalDate registrationDate,
        String address,
        boolean isActive
) {}
