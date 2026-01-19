package com.company.verification.verification_service.backend;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public record BackendResult(
        BackendStatus status,
        BackendCompanyDto company,
        List<BackendCompanyDto> otherResults
) {
}
