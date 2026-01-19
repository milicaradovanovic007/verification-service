package com.company.verification.verification_service.verification;

import com.company.verification.verification_service.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class VerificationService {

    private final VerificationRepository repository;
    private final VerificationMapper mapper;

    @Transactional
    public void save(VerificationRequest request) {
        var entity = repository.findById(request.verificationId())
                .map(existing -> {
                    mapper.update(existing, request);
                    return existing;
                })
                .orElseGet(() -> mapper.toEntity(request));

        repository.save(entity);
    }

    public Verification findById(UUID verificationId) {
        return repository.findById(verificationId).orElseThrow(() -> new NotFoundException("Verification not found"));
    }
}
