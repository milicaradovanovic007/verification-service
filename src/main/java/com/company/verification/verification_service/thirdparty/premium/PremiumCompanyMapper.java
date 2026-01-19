package com.company.verification.verification_service.thirdparty.premium;

import com.company.verification.verification_service.config.VerificationServiceMapperConfig;
import com.company.verification.verification_service.thirdparty.Company;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = VerificationServiceMapperConfig.class)
public interface PremiumCompanyMapper {

    @Mapping(target = "cin", source = "companyIdentificationNumber")
    @Mapping(target = "name", source = "companyName")
    @Mapping(target = "address", source = "fullAddress")
    Company toCompany(PremiumCompanyFileDto dto);

    @Mapping(target = "companyIdentificationNumber", source = "cin")
    @Mapping(target = "companyName", source = "name")
    @Mapping(target = "companyFullAddress", source = "address")
    PremiumCompanyResponse toResponse(Company company);
}
