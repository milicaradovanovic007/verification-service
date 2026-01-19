package com.company.verification.verification_service.backend;

import com.company.verification.verification_service.integration.thirdparty.FreeThirdPartyClient;
import com.company.verification.verification_service.integration.thirdparty.PremiumThirdPartyClient;
import com.company.verification.verification_service.thirdparty.ThirdPartySource;
import com.company.verification.verification_service.thirdparty.free.FreeCompanyResponse;
import com.company.verification.verification_service.thirdparty.premium.PremiumCompanyResponse;
import com.company.verification.verification_service.verification.VerificationRepository;
import feign.FeignException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
class BackendIntegrationTest {

    @Autowired MockMvc mockMvc;

    @Autowired VerificationRepository verificationRepository;

    @MockitoBean FreeThirdPartyClient freeThirdPartyClient;
    @MockitoBean PremiumThirdPartyClient premiumThirdPartyClient;

    private static final String ENDPOINT = "/backend-service";

    @Test
    @DisplayName("FREE has active -> returns FOUND; persists source=FREE; premium not called")
    @Sql(scripts = "classpath:db_scripts/clean_up_verification.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:db_scripts/clean_up_verification.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void flow_found_fromFree_persists() throws Exception {
        var vid = UUID.fromString("e385a750-29b1-4f2b-a5c5-f77d69151dd9");
        var query = "GZ98L";

        var inactive = FreeCompanyResponse.builder()
                .cin("X")
                .name("Inactive")
                .isActive(false)
                .build();

        var active = FreeCompanyResponse.builder()
                .cin("GZ98L-1")
                .name("Active")
                .isActive(true)
                .build();

        when(freeThirdPartyClient.search(query)).thenReturn(List.of(inactive, active));

        mockMvc.perform(get(ENDPOINT)
                        .param("verificationId", vid.toString())
                        .param("query", query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationId").value(vid.toString()))
                .andExpect(jsonPath("$.query").value(query))
                .andExpect(jsonPath("$.result.status").value("FOUND"));

        verify(premiumThirdPartyClient, never()).search(anyString());

        var saved = verificationRepository.findById(vid).orElseThrow();

        assertEquals(vid, saved.getVerificationId());
        assertEquals(query, saved.getQuery());
        assertEquals(ThirdPartySource.FREE, saved.getSource());
    }

    @Test
    @DisplayName("FREE returns no active -> falls back to PREMIUM; if premium has active => FOUND; persists source=PREMIUM")
    @Sql(scripts = "classpath:db_scripts/clean_up_verification.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:db_scripts/clean_up_verification.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void flow_freeNoActive_premiumFound_persistsPremium() throws Exception {
        var vid = UUID.fromString("e385a750-29b1-4f2b-a5c5-f77d69151dd9");
        var query = "GZ98L";

        var freeInactive = FreeCompanyResponse.builder()
                .cin("GZ98L-0")
                .name("Inactive")
                .isActive(false)
                .build();

        when(freeThirdPartyClient.search(query)).thenReturn(List.of(freeInactive));

        var premiumActive = PremiumCompanyResponse.builder()
                .companyIdentificationNumber("GZ98L-P1")
                .companyName("Premium Active")
                .isActive(true)
                .build();

        when(premiumThirdPartyClient.search(query)).thenReturn(List.of(premiumActive));

        mockMvc.perform(get(ENDPOINT)
                        .param("verificationId", vid.toString())
                        .param("query", query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.status").value("FOUND"));

        var saved = verificationRepository.findById(vid).orElseThrow();
        assertEquals(ThirdPartySource.PREMIUM, saved.getSource());
    }

    @Test
    @DisplayName("FREE 503 -> falls back to PREMIUM; premium has no active => NO_RESULTS; persists source=PREMIUM")
    @Sql(scripts = "classpath:db_scripts/clean_up_verification.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:db_scripts/clean_up_verification.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void flow_free503_premiumNoResults_persistsPremium() throws Exception {
        var vid = UUID.fromString("e385a750-29b1-4f2b-a5c5-f77d69151dd9");
        var query = "GZ98L";

        var free503 = mock(FeignException.class);
        when(free503.status()).thenReturn(503);
        when(freeThirdPartyClient.search(query)).thenThrow(free503);

        when(premiumThirdPartyClient.search(query)).thenReturn(List.of());

        mockMvc.perform(get(ENDPOINT)
                        .param("verificationId", vid.toString())
                        .param("query", query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.status").value("NO_RESULTS"));

        var saved = verificationRepository.findById(vid).orElseThrow();
        assertEquals(ThirdPartySource.PREMIUM, saved.getSource());
    }

    @Test
    @DisplayName("FREE 503 + PREMIUM 503 -> returns THIRD_PARTIES_DOWN; persists source=NONE")
    @Sql(scripts = "classpath:db_scripts/clean_up_verification.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:db_scripts/clean_up_verification.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void flow_both503_thirdPartiesDown_persistsNone() throws Exception {
        var vid = UUID.fromString("e385a750-29b1-4f2b-a5c5-f77d69151dd9");
        var query = "GZ98L";

        var free503 = mock(FeignException.class);
        when(free503.status()).thenReturn(503);
        when(freeThirdPartyClient.search(query)).thenThrow(free503);

        var premium503 = mock(FeignException.class);
        when(premium503.status()).thenReturn(503);
        when(premiumThirdPartyClient.search(query)).thenThrow(premium503);

        mockMvc.perform(get(ENDPOINT)
                        .param("verificationId", vid.toString())
                        .param("query", query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.status").value("THIRD_PARTIES_DOWN"));

        var saved = verificationRepository.findById(vid).orElseThrow();
        assertEquals(ThirdPartySource.NONE, saved.getSource());
    }

    @Test
    @DisplayName("FREE throws non-503 FeignException -> propagates (expect 500) and does NOT persist")
    @Sql(scripts = "classpath:db_scripts/clean_up_verification.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:db_scripts/clean_up_verification.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void flow_freeNon503_propagates_noPersist() throws Exception {
        var vid = UUID.fromString("e385a750-29b1-4f2b-a5c5-f77d69151dd9");
        var query = "GZ98L";

        var free500 = mock(FeignException.class);
        when(free500.status()).thenReturn(500);
        when(freeThirdPartyClient.search(query)).thenThrow(free500);

        mockMvc.perform(get(ENDPOINT)
                        .param("verificationId", vid.toString())
                        .param("query", query))
                .andExpect(status().isInternalServerError());

        assertTrue(verificationRepository.findById(vid).isEmpty());
        verifyNoInteractions(premiumThirdPartyClient);
    }
}
