package com.company.verification.verification_service.backend;

import com.company.verification.verification_service.integration.thirdparty.FreeThirdPartyClient;
import com.company.verification.verification_service.integration.thirdparty.PremiumThirdPartyClient;
import com.company.verification.verification_service.thirdparty.Company;
import com.company.verification.verification_service.thirdparty.ThirdPartySource;
import com.company.verification.verification_service.thirdparty.free.FreeCompanyResponse;
import com.company.verification.verification_service.thirdparty.premium.PremiumCompanyResponse;
import com.company.verification.verification_service.verification.VerificationRequest;
import com.company.verification.verification_service.verification.VerificationService;
import feign.FeignException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BackendServiceTest {

    @Mock FreeThirdPartyClient freeThirdPartyClient;
    @Mock PremiumThirdPartyClient premiumThirdPartyClient;
    @Mock VerificationService verificationService;
    @Mock BackendResponseFactory backendResponseFactory;
    @Mock BackendCompanyMapper mapper;

    @InjectMocks BackendService backendService;

    private static final UUID VID = UUID.fromString("e385a750-29b1-4f2b-a5c5-f77d69151dd9");
    private static final String QUERY = "GZ98L";

    @Test
    @DisplayName("returns FOUND from FREE when free has active companies; persists with source FREE; premium not called")
    void verify_found_fromFree() {
        var freeCompanyResponse1 = FreeCompanyResponse.builder()
                .build();
        var freeCompanyResponse2 = FreeCompanyResponse.builder()
                .build();

        var inactive = Company.builder().cin("X").isActive(false).name("Inactive").build();
        var active = Company.builder().cin("A").isActive(true).name("Active").build();

        when(freeThirdPartyClient.search(QUERY)).thenReturn(List.of(freeCompanyResponse1, freeCompanyResponse2));
        when(mapper.toCompany(freeCompanyResponse1)).thenReturn(inactive);
        when(mapper.toCompany(freeCompanyResponse2)).thenReturn(active);

        var result = BackendResult.builder().status(BackendStatus.FOUND).build();
        var response = BackendResponse.builder()
                .verificationId(VID)
                .query(QUERY)
                .result(result)
                .build();

        when(backendResponseFactory.found(eq(VID), eq(QUERY), anyList())).thenReturn(response);

        var actual = backendService.verify(VID, QUERY);

        assertSame(response, actual);

        verify(freeThirdPartyClient).search(QUERY);
        verify(premiumThirdPartyClient, never()).search(anyString());

        var captor = ArgumentCaptor.forClass(VerificationRequest.class);
        verify(verificationService).save(captor.capture());

        var saved = captor.getValue();
        assertEquals(VID, saved.verificationId());
        assertEquals(QUERY, saved.query());
        assertEquals(ThirdPartySource.FREE, saved.source());
        assertEquals(result, saved.result());

        verifyNoMoreInteractions(verificationService);
    }

    @Test
    @DisplayName("falls back to PREMIUM when FREE has no active companies; if premium has active -> FOUND and persists PREMIUM")
    void verify_fallbackToPremium_found() {
        var freeCompanyResponse1 = FreeCompanyResponse.builder()
                .build();
        var inactive = Company.builder().cin("X").isActive(false).name("Inactive").build();

        when(freeThirdPartyClient.search(QUERY)).thenReturn(List.of(freeCompanyResponse1));
        when(mapper.toCompany(freeCompanyResponse1)).thenReturn(inactive);

        var premiumDto = PremiumCompanyResponse.builder()
                .build();
        var premiumActive = Company.builder().cin("P").isActive(true).name("PremiumActive").build();

        when(premiumThirdPartyClient.search(QUERY)).thenReturn(List.of(premiumDto));
        when(mapper.toCompany(premiumDto)).thenReturn(premiumActive);

        var result = BackendResult.builder().status(BackendStatus.FOUND).build();
        var response = BackendResponse.builder()
                .verificationId(VID)
                .query(QUERY)
                .result(result)
                .build();

        when(backendResponseFactory.found(VID, QUERY, List.of(premiumActive))).thenReturn(response);

        var actual = backendService.verify(VID, QUERY);

        assertSame(response, actual);

        verify(freeThirdPartyClient).search(QUERY);
        verify(premiumThirdPartyClient).search(QUERY);

        var captor = ArgumentCaptor.forClass(VerificationRequest.class);
        verify(verificationService).save(captor.capture());

        var saved = captor.getValue();
        assertEquals(ThirdPartySource.PREMIUM, saved.source());
        assertEquals(result, saved.result());
    }

    @Test
    @DisplayName("falls back to PREMIUM when FREE has no active; premium has none -> NO_RESULTS and persists PREMIUM")
    void verify_premiumNoResults() {
        when(freeThirdPartyClient.search(QUERY)).thenReturn(List.of());

        var premiumCompanyResponse = PremiumCompanyResponse.builder()
                .build();
        var premiumInactive = Company.builder().cin("P").isActive(false).name("PremiumInactive").build();

        when(premiumThirdPartyClient.search(QUERY)).thenReturn(List.of(premiumCompanyResponse));
        when(mapper.toCompany(premiumCompanyResponse)).thenReturn(premiumInactive);

        var result = BackendResult.builder().status(BackendStatus.NO_RESULTS).build();
        var response = BackendResponse.builder()
                .verificationId(VID)
                .query(QUERY)
                .result(result)
                .build();

        when(backendResponseFactory.noResults(VID, QUERY)).thenReturn(response);

        var actual = backendService.verify(VID, QUERY);

        assertSame(response, actual);

        var captor = ArgumentCaptor.forClass(VerificationRequest.class);
        verify(verificationService).save(captor.capture());
        assertEquals(ThirdPartySource.PREMIUM, captor.getValue().source());
        assertEquals(result, captor.getValue().result());
    }

    @Test
    @DisplayName("when FREE throws FeignException 503 -> falls back to PREMIUM")
    void verify_free503_fallbackToPremium() {
        var free503 = mock(FeignException.class);
        when(free503.status()).thenReturn(503);

        when(freeThirdPartyClient.search(QUERY)).thenThrow(free503);

        when(premiumThirdPartyClient.search(QUERY)).thenReturn(List.of());

        var response = BackendResponse.builder()
                .verificationId(VID)
                .query(QUERY)
                .result(BackendResult.builder().status(BackendStatus.NO_RESULTS).build())
                .build();
        when(backendResponseFactory.noResults(VID, QUERY)).thenReturn(response);

        var actual = backendService.verify(VID, QUERY);

        assertSame(response, actual);
        verify(premiumThirdPartyClient).search(QUERY);
    }

    @Test
    @DisplayName("when FREE throws FeignException non-503 -> rethrows and does not persist")
    void verify_freeNon503_rethrow() {
        var free400 = mock(FeignException.class);
        when(free400.status()).thenReturn(400);

        when(freeThirdPartyClient.search(QUERY)).thenThrow(free400);

        assertThrows(FeignException.class, () -> backendService.verify(VID, QUERY));

        verifyNoInteractions(premiumThirdPartyClient);
        verifyNoInteractions(backendResponseFactory);
        verifyNoInteractions(verificationService);
    }

    @Test
    @DisplayName("when PREMIUM throws FeignException 503 -> returns THIRD_PARTIES_DOWN and persists NONE")
    void verify_premium503_thirdPartiesDown() {
        when(freeThirdPartyClient.search(QUERY)).thenReturn(List.of());

        var premium503 = mock(FeignException.class);
        when(premium503.status()).thenReturn(503);

        when(premiumThirdPartyClient.search(QUERY)).thenThrow(premium503);

        var result = BackendResult.builder().status(BackendStatus.THIRD_PARTIES_DOWN).build();
        var response = BackendResponse.builder()
                .verificationId(VID)
                .query(QUERY)
                .result(result)
                .build();

        when(backendResponseFactory.thirdPartiesDown(VID, QUERY)).thenReturn(response);

        var actual = backendService.verify(VID, QUERY);

        assertSame(response, actual);

        var captor = ArgumentCaptor.forClass(VerificationRequest.class);
        verify(verificationService).save(captor.capture());

        var saved = captor.getValue();
        assertEquals(ThirdPartySource.NONE, saved.source());
        assertEquals(result, saved.result());
    }

    @Test
    @DisplayName("when PREMIUM throws FeignException non-503 -> rethrows and does not persist")
    void verify_premiumNon503_rethrow() {
        when(freeThirdPartyClient.search(QUERY)).thenReturn(List.of());

        var premium500 = mock(FeignException.class);
        when(premium500.status()).thenReturn(500);

        when(premiumThirdPartyClient.search(QUERY)).thenThrow(premium500);

        assertThrows(FeignException.class, () -> backendService.verify(VID, QUERY));

        verifyNoInteractions(verificationService);
        verify(backendResponseFactory, never()).thirdPartiesDown(any(), any());
        verify(backendResponseFactory, never()).noResults(any(), any());
        verify(backendResponseFactory, never()).found(any(), any(), any());
    }
}
