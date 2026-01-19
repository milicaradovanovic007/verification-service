package com.company.verification.verification_service.verification;

import com.company.verification.verification_service.backend.BackendResult;
import com.company.verification.verification_service.thirdparty.ThirdPartySource;
import lombok.Builder;

import java.util.UUID;

@Builder
public record VerificationRequest(
        UUID verificationId,
        String query,
        ThirdPartySource source,
        BackendResult result
) {}
