package com.mercedesbenz.om.pub.contoller;

import com.mercedesbenz.om.common.dto.bbc.BuildabilityRequestDto;
import com.mercedesbenz.om.common.dto.error.ErrorDto;
import com.mercedesbenz.om.common.service.BuildabilityService;
import com.mercedesbenz.om.common.service.CountryService;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.common.swagger.error.BBKP404;
import com.mercedesbenz.om.common.swagger.error.BBKP400;
import com.mercedesbenz.om.common.util.CustomerAuthorizationUtils;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.pub.util.LoggerUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static com.mercedesbenz.om.common.util.OmConstants.*;

@Slf4j
@RestController
@RequestMapping(value = "/api/v1/buildability-check",
        consumes = MediaType.APPLICATION_JSON_VALUE)
public record ApiV1BuildabilityCheckController(BuildabilityService service, CountryService countryService, SystemStatusService systemStatusService) {

    @Operation(summary = "Check Buildability",
            description = "This endpoint is used for performing a buildability check for a given vehicle configuration.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Buildability Check Completed Successfully",
                    content = @Content
            ),
            @ApiResponse(responseCode = "400",
                    description = "Bad request ==> refer to message tag in response for further details",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = BBKP400.class))
            ),
            @ApiResponse(responseCode = "401",
                    description = "Not authorized to query respective master data, e.g. due to missing/incorrect client certificate or x-api-key",
                    content = @Content
            ),
            @ApiResponse(responseCode = "403",
                    description = "Missing or incorrect OAUTH 2.0 token",
                    content = @Content
            ),
            @ApiResponse(responseCode = "404",
                    description = "Entity not found ==> refer to message tag in response for further details",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = BBKP404.class))
            ),
            @ApiResponse(responseCode = "500",
                    description = "Request must contain contract party id or internal system error arising in the OR backend ==> refer to message tag in response for further details.",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class))
            )
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Request body",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = BuildabilityRequestDto.class)
            )
    )
    @PostMapping
    public void buildabilityCheck(
        @RequestBody @Valid BuildabilityRequestDto dto) {
        LogUtil.logStartWithTags(PROCESS_BUILDABILITY_CHECK, Map.of(
                "portfolioId", String.valueOf(dto.getPortfolioId()),
                "customerNumber", CustomerAuthorizationUtils.getCustomerNumber()
        ));
        log.info("Buildability Request: {}", LoggerUtil.convertToJson(dto));
        systemStatusService.validateSystemStatus();
        service.checkWithCustomerValidation(CustomerAuthorizationUtils.getCustomerNumber(), dto);
        LogUtil.logEnd();
    }
}
