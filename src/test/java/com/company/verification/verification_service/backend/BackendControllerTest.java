package com.company.verification.verification_service.backend;

import com.company.verification.verification_service.config.JpaAuditingConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = BackendController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JpaAuditingConfig.class
        )
)
class BackendControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    BackendService backendService;

    private static final String ENDPOINT = "/backend-service";

    @Test
    @DisplayName("GET /backend-service -> 200 when request is valid")
    void verify_ok_200() throws Exception {
        var verificationId = UUID.fromString("e385a750-29b1-4f2b-a5c5-f77d69151dd9");
        var query = "GZ98L";

        var response = BackendResponse.builder()
                .verificationId(verificationId)
                .query(query)
                .result(BackendResult.builder().status(BackendStatus.NO_RESULTS).build())
                .build();

        when(backendService.verify(eq(verificationId), eq(query))).thenReturn(response);

        mockMvc.perform(get(ENDPOINT)
                        .param("verificationId", verificationId.toString())
                        .param("query", query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationId").value(verificationId.toString()))
                .andExpect(jsonPath("$.query").value(query))
                .andExpect(jsonPath("$.result.status").value("NO_RESULTS"));

        verify(backendService, times(1)).verify(eq(verificationId), eq(query));
        verifyNoMoreInteractions(backendService);
    }

    @Test
    @DisplayName("GET /backend-service -> 400 when query is blank")
    void verify_badRequest_400_whenQueryBlank() throws Exception {
        var verificationId = UUID.fromString("e385a750-29b1-4f2b-a5c5-f77d69151dd9");

        mockMvc.perform(get("/backend-service")
                        .param("verificationId", verificationId.toString())
                        .param("query", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field").value("query"));

        verifyNoInteractions(backendService);
    }

    @Test
    @DisplayName("GET /backend-service -> 400 when query is missing")
    void verify_badRequest_400_whenQueryMissing() throws Exception {
        var verificationId = UUID.fromString("e385a750-29b1-4f2b-a5c5-f77d69151dd9");

        mockMvc.perform(get("/backend-service")
                        .param("verificationId", verificationId.toString()))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(backendService);
    }

    @Test
    @DisplayName("GET /backend-service -> 400 when verificationId is missing")
    void verify_badRequest_400_whenVerificationIdMissing() throws Exception {
        mockMvc.perform(get("/backend-service")
                        .param("query", "ABC"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(backendService);
    }

    @Test
    @DisplayName("GET /backend-service -> 400 when verificationId is not a UUID")
    void verify_badRequest_400_whenVerificationIdNotUuid() throws Exception {
        mockMvc.perform(get("/backend-service")
                        .param("verificationId", "not-a-uuid")
                        .param("query", "ABC"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(backendService);
    }
}
