package com.company.verification.verification_service.thirdparty.premium;

import com.company.verification.verification_service.thirdparty.ThirdPartyProvider;
import com.company.verification.verification_service.thirdparty.Company;
import com.company.verification.verification_service.thirdparty.ThirdPartySource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.company.verification.verification_service.thirdparty.ThirdPartySource.PREMIUM;

@Component
public class PremiumThirdPartyProvider implements ThirdPartyProvider {

    private final PremiumCompanyRepository repository;
    private final double unavailabilityRate;

    public PremiumThirdPartyProvider(
            PremiumCompanyRepository repository,
            @Value("${third-party.premium.unavailability-rate}") double unavailabilityRate
    ) {
        this.repository = repository;
        this.unavailabilityRate = unavailabilityRate;
    }

    @Override
    public ThirdPartySource source() {
        return PREMIUM;
    }

    @Override
    public double unavailabilityRate() {
        return unavailabilityRate;
    }

    @Override
    public List<Company> companies() {
        return repository.findAll();
    }
}
