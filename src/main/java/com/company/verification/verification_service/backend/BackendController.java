package com.company.verification.verification_service.backend;

import com.company.verification.verification_service.common.response.ValidationErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Backend Service API")
@RequiredArgsConstructor
@Validated
@RequestMapping("/backend-service")
@RestController
public class BackendController {

    private final BackendService backendService;

    @Operation(summary = "Fetches active companies from Free or Premium Third Party that match query")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Verification result (FOUND, NO_RESULTS or THIRD_PARTIES_DOWN)",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BackendResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request (e.g., blank query)",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ValidationErrorResponse.class)
                    )
            )
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public BackendResponse verify(
            @RequestParam @NotNull UUID verificationId,
            @RequestParam @NotBlank String query
    ) {
        return backendService.verify(verificationId, query);
    }
}
