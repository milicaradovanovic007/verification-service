package com.company.verification.verification_service.thirdparty.free;

import com.company.verification.verification_service.thirdparty.ThirdPartyProvider;
import com.company.verification.verification_service.thirdparty.Company;
import com.company.verification.verification_service.thirdparty.ThirdPartySource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.company.verification.verification_service.thirdparty.ThirdPartySource.FREE;

@Component
public class FreeThirdPartyProvider implements ThirdPartyProvider {

    private final FreeCompanyRepository repository;
    private final double unavailabilityRate;

    public FreeThirdPartyProvider(
            FreeCompanyRepository repository,
            @Value("${third-party.free.unavailability-rate}") double unavailabilityRate
    ) {
        this.repository = repository;
        this.unavailabilityRate = unavailabilityRate;
    }

    @Override
    public ThirdPartySource source() {
        return FREE;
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
