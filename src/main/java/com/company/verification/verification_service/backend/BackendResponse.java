package com.company.verification.verification_service.backend;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public record BackendResponse(
        UUID verificationId,
        String query,
        BackendResult result
) {}
