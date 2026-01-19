package com.company.verification.verification_service.thirdparty.free;

import com.company.verification.verification_service.util.JsonClasspathLoader;
import com.company.verification.verification_service.thirdparty.Company;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FreeCompanyRepository {

    private static final String RESOURCE = "free_service_companies.json";
    private final List<Company> companies;

    public FreeCompanyRepository(JsonClasspathLoader loader, FreeCompanyMapper mapper) {
        List<FreeCompanyFileDto> raw = loader.loadList(RESOURCE, new TypeReference<>() {});
        this.companies = raw.stream().map(mapper::toCompany).toList();
    }

    public List<Company> findAll() {
        return companies;
    }
}


