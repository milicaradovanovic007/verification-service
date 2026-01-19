package com.company.verification.verification_service.thirdparty;

import java.util.List;

public interface ThirdPartyProvider {
    ThirdPartySource source();
    double unavailabilityRate();
    List<Company> companies();
}
