package com.company.verification.verification_service.thirdparty;

import com.company.verification.verification_service.exception.ThirdPartyUnavailableException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ThirdPartyService {

    public List<Company> search(ThirdPartyProvider provider, String query) {
        if (ThreadLocalRandom.current().nextDouble() < provider.unavailabilityRate()) {
            throw new ThirdPartyUnavailableException(provider.source(), provider.source() + " unavailable");
        }
        return provider.companies().stream()
                .filter(c -> c.cin() != null && c.cin().contains(query))
                .toList();
    }
}
