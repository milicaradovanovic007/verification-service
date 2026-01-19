package com.company.verification.verification_service.thirdparty.premium;

import com.company.verification.verification_service.config.JpaAuditingConfig;
import com.company.verification.verification_service.exception.ThirdPartyUnavailableException;
import com.company.verification.verification_service.thirdparty.Company;
import com.company.verification.verification_service.thirdparty.ThirdPartyService;
import com.company.verification.verification_service.thirdparty.ThirdPartySource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = PremiumThirdPartyController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JpaAuditingConfig.class
        )
)
class PremiumThirdPartyControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ThirdPartyService service;

    @MockitoBean
    PremiumThirdPartyProvider provider;

    @MockitoBean
    PremiumCompanyMapper mapper;

    private static final String ENDPOINT = "/premium-third-party";

    @Test
    @DisplayName("GET /premium-third-party -> 200 when request is valid")
    void get_ok_200() throws Exception {
        String query = "GZ98L";

        Company c1 = Company.builder().cin("GZ98L-1").isActive(true).name("A").build();
        Company c2 = Company.builder().cin("GZ98L-2").isActive(true).name("B").build();

        PremiumCompanyResponse r1 = PremiumCompanyResponse.builder().companyIdentificationNumber("GZ98L-1").companyName("A").build();
        PremiumCompanyResponse r2 = PremiumCompanyResponse.builder().companyIdentificationNumber("GZ98L-2").companyName("B").build();

        when(service.search(eq(provider), eq(query))).thenReturn(List.of(c1, c2));
        when(mapper.toResponse(c1)).thenReturn(r1);
        when(mapper.toResponse(c2)).thenReturn(r2);

        mockMvc.perform(get(ENDPOINT).param("query", query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].companyIdentificationNumber").value("GZ98L-1"))
                .andExpect(jsonPath("$[1].companyIdentificationNumber").value("GZ98L-2"));

        verify(service, times(1)).search(eq(provider), eq(query));
        verify(mapper, times(1)).toResponse(c1);
        verify(mapper, times(1)).toResponse(c2);
        verifyNoMoreInteractions(service, mapper);
    }

    @Test
    @DisplayName("GET /premium-third-party -> 400 when query is blank")
    void get_badRequest_400_whenQueryBlank() throws Exception {
        mockMvc.perform(get(ENDPOINT).param("query", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field").value("query"));

        verifyNoInteractions(service, mapper, provider);
    }

    @Test
    @DisplayName("GET /premium-third-party -> 400 when query is missing")
    void get_badRequest_400_whenQueryMissing() throws Exception {
        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service, mapper, provider);
    }

    @Test
    @DisplayName("GET /premium-third-party -> 503 when provider is unavailable")
    void get_serviceUnavailable_503_whenProviderDown() throws Exception {
        String query = "ABC";

        when(service.search(eq(provider), eq(query)))
                .thenThrow(new ThirdPartyUnavailableException(ThirdPartySource.PREMIUM, "PREMIUM unavailable"));

        mockMvc.perform(get(ENDPOINT).param("query", query))
                .andExpect(status().isServiceUnavailable());

        verify(service, times(1)).search(eq(provider), eq(query));
        verifyNoMoreInteractions(service);
        verifyNoInteractions(mapper);
    }
}
