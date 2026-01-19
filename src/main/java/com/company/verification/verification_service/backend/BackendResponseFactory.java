package com.company.verification.verification_service.backend;

import com.company.verification.verification_service.thirdparty.Company;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Component
public class BackendResponseFactory {

   private final BackendCompanyMapper mapper;

   public BackendResponse found(UUID verificationId, String query, List<Company> activeCompanies) {
      var firstActiveCompany = activeCompanies.getFirst();

      var otherCompanies = activeCompanies.size() > 1 ? activeCompanies.subList(1, activeCompanies.size())
              .stream()
              .map(mapper::toDto)
              .toList()
              : null;

      var result = BackendResult.builder()
              .status(BackendStatus.FOUND)
              .company(mapper.toDto(firstActiveCompany))
              .otherResults(otherCompanies)
              .build();

      return BackendResponse.builder()
              .verificationId(verificationId)
              .query(query)
              .result(result)
              .build();
   }

   public BackendResponse noResults(UUID verificationId, String query) {
      var result = BackendResult.builder()
              .status(BackendStatus.NO_RESULTS)
              .build();

      return BackendResponse.builder()
              .verificationId(verificationId)
              .query(query)
              .result(result)
              .build();
   }

   public BackendResponse thirdPartiesDown(UUID verificationId, String query) {
      var result = BackendResult.builder()
              .status(BackendStatus.THIRD_PARTIES_DOWN)
              .build();

      return BackendResponse.builder()
              .verificationId(verificationId)
              .query(query)
              .result(result)
              .build();
   }
}
