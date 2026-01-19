package com.company.verification.verification_service.backend;

import com.company.verification.verification_service.integration.thirdparty.FreeThirdPartyClient;
import com.company.verification.verification_service.integration.thirdparty.PremiumThirdPartyClient;
import com.company.verification.verification_service.thirdparty.Company;
import com.company.verification.verification_service.thirdparty.ThirdPartySource;
import com.company.verification.verification_service.verification.*;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class BackendService {

    private final FreeThirdPartyClient freeThirdPartyClient;
    private final PremiumThirdPartyClient premiumThirdPartyClient;
    private final VerificationService verificationService;
    private final BackendResponseFactory backendResponseFactory;
    private final BackendCompanyMapper mapper;

    public BackendResponse verify(UUID verificationId, String query) {
        try {
            var freeActiveCompanies = freeThirdPartyClient.search(query)
                    .stream()
                    .map(mapper::toCompany)
                    .filter(Company::isActive)
                    .toList();

            if (!freeActiveCompanies.isEmpty()) {
                var response = backendResponseFactory.found(verificationId, query, freeActiveCompanies);
                persistVerification(
                        verificationId,
                        query,
                        response,
                        ThirdPartySource.FREE
                );
                return response;
            }
        } catch (FeignException e) {
            if (e.status() != 503) {
                throw e;
            }
        }

        try {
            var premiumActiveCompanies = premiumThirdPartyClient.search(query)
                    .stream()
                    .map(mapper::toCompany)
                    .filter(Company::isActive)
                    .toList();

            BackendResponse response;

            if (!premiumActiveCompanies.isEmpty()) {
                response = backendResponseFactory.found(verificationId, query, premiumActiveCompanies);
            } else {
                response = backendResponseFactory.noResults(verificationId, query);
            }
            persistVerification(
                    verificationId,
                    query,
                    response,
                    ThirdPartySource.PREMIUM
            );
            return response;

        } catch (FeignException e) {
            if (e.status() == 503) {
                var response = backendResponseFactory.thirdPartiesDown(verificationId, query);
                persistVerification(
                        verificationId,
                        query,
                        response,
                        ThirdPartySource.NONE
                );
                return response;
            }
            throw e;
        }
    }

    private void persistVerification(
            UUID verificationId,
            String query,
            BackendResponse response,
            ThirdPartySource source
    ) {
        verificationService.save(
                VerificationRequest.builder()
                        .verificationId(verificationId)
                        .query(query)
                        .result(response.result())
                        .source(source)
                        .build()
        );
    }

}
