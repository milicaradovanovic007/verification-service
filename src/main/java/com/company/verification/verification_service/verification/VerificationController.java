package com.company.verification.verification_service.verification;

import com.company.verification.verification_service.common.response.ErrorResponse;
import com.company.verification.verification_service.common.response.ValidationErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Verifications API")
@Validated
@RequiredArgsConstructor
@RequestMapping("/verifications")
@RestController
public class VerificationController {

    private final VerificationService service;
    private final VerificationMapper mapper;

    @Operation(summary = "Retrieve verification by verificationId")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Verification details",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = VerificationResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid verificationId format",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ValidationErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Verification not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @GetMapping(value = "/{verificationId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public VerificationResponse get(@PathVariable @NotNull UUID verificationId) {
        return mapper.toResponse(service.findById(verificationId));
    }
}
