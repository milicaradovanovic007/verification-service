package com.company.verification.verification_service.thirdparty.premium;

import com.company.verification.verification_service.util.JsonClasspathLoader;
import com.company.verification.verification_service.thirdparty.Company;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PremiumCompanyRepository {

    private static final String RESOURCE = "premium_service_companies.json";

    private final List<Company> companies;

    public PremiumCompanyRepository(
            JsonClasspathLoader loader,
            PremiumCompanyMapper mapper
    ) {
        List<PremiumCompanyFileDto> raw = loader.loadList(RESOURCE, new TypeReference<>() {});
        this.companies = raw.stream().map(mapper::toCompany).toList();
    }

    public List<Company> findAll() {
        return companies;
    }
}
