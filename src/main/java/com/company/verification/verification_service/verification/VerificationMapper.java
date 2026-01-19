package com.company.verification.verification_service.verification;

import com.company.verification.verification_service.config.VerificationServiceMapperConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = VerificationServiceMapperConfig.class)
public interface VerificationMapper {

    VerificationResponse toResponse(Verification entity);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Verification toEntity(VerificationRequest request);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(@MappingTarget Verification entity, VerificationRequest request);
}
