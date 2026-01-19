package com.company.verification.verification_service.thirdparty.premium;

import com.company.verification.verification_service.thirdparty.Company;
import com.company.verification.verification_service.thirdparty.ThirdPartySource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PremiumThirdPartyProviderTest {

    @Mock
    PremiumCompanyRepository repository;

    @Test
    @DisplayName("source() returns PREMIUM")
    void source_returnsPremium() {
        var provider = new PremiumThirdPartyProvider(repository, 0.1);

        assertEquals(ThirdPartySource.PREMIUM, provider.source());
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("unavailabilityRate() returns value from constructor")
    void unavailabilityRate_returnsCtorValue() {
        var provider = new PremiumThirdPartyProvider(repository, 0.1);

        assertEquals(0.1, provider.unavailabilityRate(), 0.000001);
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("companies() delegates to repository.findAll()")
    void companies_delegatesToRepo() {
        var companies = List.of(
                Company.builder().cin("AAA").isActive(true).name("A").build(),
                Company.builder().cin("BBB").isActive(false).name("B").build()
        );

        when(repository.findAll()).thenReturn(companies);

        var provider = new PremiumThirdPartyProvider(repository, 0.1);

        var actual = provider.companies();

        assertSame(companies, actual);
        verify(repository, times(1)).findAll();
        verifyNoMoreInteractions(repository);
    }
}
