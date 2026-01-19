package com.company.verification.verification_service.common.response;

import java.util.List;

public record ValidationErrorResponse(
    String error, int status, List<ViolationResponse> violations) {}
