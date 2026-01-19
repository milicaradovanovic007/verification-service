package com.company.verification.verification_service.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@RequiredArgsConstructor
@Component
public class JsonClasspathLoader {

    private final ObjectMapper objectMapper;

    public <T> List<T> loadList(String resourceName, TypeReference<List<T>> type) {
        try (InputStream is = new ClassPathResource(resourceName).getInputStream()) {
            return objectMapper.readValue(is, type);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load " + resourceName, e);
        }
    }
}
