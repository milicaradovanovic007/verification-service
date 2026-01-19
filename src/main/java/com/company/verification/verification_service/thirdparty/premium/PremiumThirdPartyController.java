package com.company.verification.verification_service.thirdparty.premium;

import com.company.verification.verification_service.common.response.ErrorResponse;
import com.company.verification.verification_service.common.response.ValidationErrorResponse;
import com.company.verification.verification_service.thirdparty.ThirdPartyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/premium-third-party")
@RequiredArgsConstructor
@Tag(name = "Backup API - Premium Third Party")
public class PremiumThirdPartyController {

    private final ThirdPartyService service;
    private final PremiumThirdPartyProvider provider;
    private final PremiumCompanyMapper mapper;

    @Operation(summary = "Fetches all companies from Premium Third Party that match query")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "List of companies matching the query",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = PremiumCompanyResponse.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error (query is blank)",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ValidationErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Premium third-party provider is temporarily unavailable (10% of the time)",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<PremiumCompanyResponse> get(@RequestParam("query") @NotBlank String query) {
        return service.search(provider, query)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }
}
