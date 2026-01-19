package com.company.verification.verification_service.verification;

import com.company.verification.verification_service.backend.BackendResult;

import java.time.Instant;

public record VerificationResponse(
        String verificationId,
        String query,
        Instant createdAt,
        Instant updatedAt,
        String source,
        BackendResult result
) {}
