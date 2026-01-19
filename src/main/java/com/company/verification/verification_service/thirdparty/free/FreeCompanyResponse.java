package com.company.verification.verification_service.thirdparty.free;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record FreeCompanyResponse(
        @JsonProperty("cin") String cin,
        @JsonProperty("name") String name,
        @JsonProperty("registration_date") String registrationDate,
        @JsonProperty("address") String address,
        @JsonProperty("is_active") boolean isActive
) {
}
