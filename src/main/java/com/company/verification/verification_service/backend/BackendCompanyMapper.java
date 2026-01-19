package com.company.verification.verification_service.backend;

import com.company.verification.verification_service.config.VerificationServiceMapperConfig;
import com.company.verification.verification_service.thirdparty.Company;
import com.company.verification.verification_service.thirdparty.free.FreeCompanyResponse;
import com.company.verification.verification_service.thirdparty.premium.PremiumCompanyResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = VerificationServiceMapperConfig.class)
public interface BackendCompanyMapper {

    Company toCompany(FreeCompanyResponse dto);

    @Mapping(source = "companyIdentificationNumber", target = "cin")
    @Mapping(source = "companyName", target = "name")
    @Mapping(source = "companyFullAddress", target = "address")
    Company toCompany(PremiumCompanyResponse dto);

    BackendCompanyDto toDto(Company company);
}
