package com.company.verification.verification_service.thirdparty.free;

import com.company.verification.verification_service.config.VerificationServiceMapperConfig;
import com.company.verification.verification_service.thirdparty.Company;
import org.mapstruct.Mapper;

@Mapper(config = VerificationServiceMapperConfig.class)
public interface FreeCompanyMapper {

    FreeCompanyResponse toResponse(Company company);

    Company toCompany(FreeCompanyFileDto dto);
}
