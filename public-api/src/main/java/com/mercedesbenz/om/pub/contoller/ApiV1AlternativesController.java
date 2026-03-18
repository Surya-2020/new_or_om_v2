package com.mercedesbenz.om.pub.contoller;

import com.mercedesbenz.om.common.dto.error.ErrorDto;
import com.mercedesbenz.om.common.dto.request.ApiV1AlternativesRequest;
import com.mercedesbenz.om.common.dto.response.ApiV1AlternativesResponseElem;
import com.mercedesbenz.om.common.service.AlternativesService;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.common.swagger.error.GetAlternatives400;
import com.mercedesbenz.om.common.swagger.error.GetAlternatives404;
import com.mercedesbenz.om.common.util.CustomerAuthorizationUtils;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.mercedesbenz.om.common.util.LogUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_ALTERNATIVES;

@Slf4j
@RestController
@RequestMapping(
    path = "/api/v1/alternatives",
    consumes = MediaType.APPLICATION_JSON_VALUE,
    produces = MediaType.APPLICATION_JSON_VALUE
)
public record ApiV1AlternativesController(AlternativesService service, SystemStatusService systemStatusService) {

  @Operation(summary = "Get Alternatives",
          description = "This endpoint is used to retrieve alternative configurations for a given vehicle portfolio. It returns valid alternatives based on a customer-specific brand and portfolio, ensuring compatibility with specific business rules.")
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200",
                  description = "List of alternatives returned successfully",
                  content = @Content(mediaType = "application/json",
                          array = @ArraySchema(schema = @Schema(implementation = ApiV1AlternativesResponseElem.class))
                  )
          ),
          @ApiResponse(responseCode = "400",
                  description = "Bad request ==> refer to message tag in response for further details",
                  content = @Content(mediaType = "application/json",
                          schema = @Schema(implementation = GetAlternatives400.class))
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
                          schema = @Schema(implementation = GetAlternatives404.class))
          ),
          @ApiResponse(responseCode = "500",
                  description = "Internal system error arising in the OR backend ==> refer to message tag in response for further details.",
                  content = @Content(mediaType = "application/json",
                          schema = @Schema(implementation = ErrorDto.class))
          )
  })
  @io.swagger.v3.oas.annotations.parameters.RequestBody(
          description = "Request body",
          required = true,
          content = @Content(
                  mediaType = "application/json",
                  schema = @Schema(implementation = ApiV1AlternativesRequest.class)
          )
  )
  @GetMapping
  public ResponseEntity<List<ApiV1AlternativesResponseElem>> alternatives(
      @RequestBody ApiV1AlternativesRequest request) {
    var customerNumber = CustomerAuthorizationUtils.getCustomerNumber();
    LogUtil.logStartWithTags(PROCESS_ALTERNATIVES, Map.of(
            "portfolioId", Optional.ofNullable(request.getPortfolioId()).orElse(0L).toString(),
            "customerNumber", customerNumber
    ));
    log.info("Entering alternatives with request: {}", request);
    systemStatusService.validateSystemStatus();
    var response = service.alternatives(customerNumber, request);
    LogUtil.logEnd();
    return ResponseEntity
        .status(HttpStatus.OK)
        .body(response);
  }
}
