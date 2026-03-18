package com.mercedesbenz.om.pub.contoller;

import com.mercedesbenz.om.common.dto.ApiV1ConstraintsResponse;
import com.mercedesbenz.om.common.dto.error.ErrorDto;
import com.mercedesbenz.om.common.dto.page.PageableResponse;
import com.mercedesbenz.om.common.dto.response.ApiV1MasterDataResponse;
import com.mercedesbenz.om.common.exception.CcsBadRequestException;
import com.mercedesbenz.om.common.exception.RegularBadRequestException;
import com.mercedesbenz.om.common.mapper.MasterDataMapper;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.common.swagger.error.*;
import com.mercedesbenz.om.common.util.CustomerAuthorizationUtils;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.common.util.OmConstants;
import java.time.LocalDate;
import java.util.Map;

import com.mercedesbenz.om.common.swagger.paginated.ApiV1MasterDataResponseSwagger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import com.mercedesbenz.om.pub.util.LoggerUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.mercedesbenz.om.common.util.OmConstants.*;

@Slf4j
@RestController
@RequestMapping(path = "/api/v1/master-data")
public record ApiV1MasterDataController(MasterDataService masterDataService, SystemStatusService systemStatusService) {
    private static final String CUSTOMER_NUMBER = "customerNumber";
    private static final String SUB_PROCESS = "subProcess";

  @Operation(summary = "Get All Master Data",
          description = "This endpoint is used to fetch all master data of the requesting API customer. Please note that this request does not have any mandatory parameter.")
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200",
                  description = "Pageable data of master data returned successfully",
                  content = @Content(mediaType = "application/json",
                          schema = @Schema(implementation = ApiV1MasterDataResponseSwagger.class))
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
                          schema = @Schema(implementation = GetAllMasterData404.class))
          ),
          @ApiResponse(responseCode = "500",
                  description = "Internal system error arising in the OR backend ==> refer to message tag in response for further details.",
                  content = @Content(mediaType = "application/json",
                          schema = @Schema(implementation = ErrorDto.class))
          )
  })
  @GetMapping
  public ResponseEntity<PageableResponse<ApiV1MasterDataResponse>> findAllByExternalReferenceNumber(
      @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, defaultValue = "1", description = "page of paginated data. Default value is 1.")) @RequestParam(defaultValue = "1") int page,
      @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, defaultValue = "100", description = "page size of paginated data. Default value is 100.")) @RequestParam(defaultValue = "100") int pageSize,
      @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, defaultValue = "configuration.productStructure", description = "sorting criteria field. Default value is configuration.productStructure.")) @RequestParam(defaultValue = "configuration.productStructure") String sort,
      @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, defaultValue = "asc", description = "sorting order. Default value is asc")) @RequestParam(defaultValue = "asc") String direction) {
      LogUtil.logStartWithTags(PROCESS_GET_MASTERDATA, Map.of(
              CUSTOMER_NUMBER, CustomerAuthorizationUtils.getCustomerNumber(),
              SUB_PROCESS, "ALL"
      ));
      log.info("Entering find all by page: {}, pageSize: {}, sort: {}, direction: {}",
              page, pageSize, sort, direction);
      var response = masterDataService.findAllByActiveAndCustomerNumber(OmConstants.ACTIVE,
              CustomerAuthorizationUtils.getCustomerNumber(),
              page, pageSize, sort, direction);
      LogUtil.logEnd();
      return ResponseEntity.ok(
              new PageableResponse<>(response.map(MasterDataMapper.INSTANCE::toResponse))
      );
  }

  @Operation(summary = "Get Master Data",
          description = "This endpoint is used to fetch master data details based on portfolio id which is mandatory and optional query parameter 'language' can also be passed to get translated vehicle descriptions.")
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200",
                  description = "Master data returned successfully",
                  content = @Content(mediaType = "application/json",
                          schema = @Schema(implementation = ApiV1MasterDataResponse.class))
          ),
          @ApiResponse(responseCode = "400",
                  description = "Bad request ==> refer to message tag in response for further details",
                  content = @Content(mediaType = "application/json",
                          schema = @Schema(implementation = GetMasterDataById400.class))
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
                          schema = @Schema(implementation = GetMasterDataById404.class))
          ),
          @ApiResponse(responseCode = "500",
                  description = "Internal system error arising in the OR backend ==> refer to message tag in response for further details.",
                  content = @Content(mediaType = "application/json",
                          schema = @Schema(implementation = ErrorDto.class))
          )
  })
  @GetMapping("/{portfolioId}")
  public ResponseEntity<ApiV1MasterDataResponse> findByPortfolioId(
      @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "portfolio id of master data")) @PathVariable("portfolioId") long portfolioId,
      @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "language"))  @RequestParam(required = false) String language) {
      LogUtil.logStartWithTags(PROCESS_GET_MASTERDATA, Map.of(
              CUSTOMER_NUMBER, CustomerAuthorizationUtils.getCustomerNumber(),
              SUB_PROCESS, "ByID",
              "portfolioId", String.valueOf(portfolioId)
      ));
      log.info("Entering findByPortfolioId with portfolioId: {}, language: {}", portfolioId, language);
      systemStatusService.validateSystemStatus();
      var response = MasterDataMapper.INSTANCE.toResponse(
            masterDataService.retrieveByPortfolioId(
                    portfolioId, CustomerAuthorizationUtils.getCustomerNumber(), language)
      );
      log.info("Master Data Response: {}", LoggerUtil.convertToJson(response));
      LogUtil.logEnd();
      return ResponseEntity.ok(response);
  }

    @Operation(summary = "Fetch Constraints",
            description = "This endpoint is used to retrieve corresponding constraints details for one particular Baumuster+NST combination valid within a particular time frame.\n"
            		+ "        \n**Date Parameters:**\r\n"
            		+ "        You must provide one of the following date parameter combinations:\r\n"
            		+ "        \n1. **Configuration/Pricing Dates**: Both configurationDate AND pricingDate together\r\n"
            		+ "        \n2. **Date Range**: Both validFromDate AND validToDate together\r\n"
            		+ "        \r\n"
            		+ "        **Important:** Do not provide both combinations simultaneously. Providing both will result in a 400 Bad Request error.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Constraints returned successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiV1ConstraintsResponse.class))
            ),
            @ApiResponse(responseCode = "400",
                    description = "Bad request ==> refer to message tag in response for further details",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GetConstraints400.class))
            ),
            @ApiResponse(responseCode = "401",
                    description = "Not authorized to query respective master data, e.g. due to missing/incorrect client certificate or x-api-key",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GetConstraints401.class))
            ),
            @ApiResponse(responseCode = "403",
                    description = "Missing or incorrect OAUTH 2.0 token",
                    content = @Content
            ),
            @ApiResponse(responseCode = "404",
                    description = "Entity not found ==> refer to message tag in response for further details",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GetConstraints404.class))
            ),
            @ApiResponse(responseCode = "500",
                    description = "Internal system error arising in the OR backend ==> refer to message tag in response for further details.",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class))
            )
    })
    @GetMapping("/constraints")
    public ResponseEntity<ApiV1ConstraintsResponse> constraints(@Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "baumuster")) @RequestParam String baumuster,
                                                                @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "national sales type")) @RequestParam String nst,
                                                                @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, pattern = YYYY_MM_DD, format = "date", description = "configuration date"))
    															@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate configurationDate,
                                                                @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, pattern = YYYY_MM_DD, format = "date", description = "pricing date"))
    															@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate pricingDate,
                                                                @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, pattern = YYYY_MM_DD, format = "date", description = "valid from date")) 
                                                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate validFromDate,                                                  
                                                                @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, pattern = YYYY_MM_DD, format = "date", description = "valid to date")) 
                                                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate validToDate,
                                                               
      @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, defaultValue = "RETAIL", description = "sales level. Default value is RETAIL.")) @RequestParam(required = false) String salesLevel,
      @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, defaultValue = DE_MARKET_CODE, description = "language, Default value is 080.")) @RequestParam(required = false, defaultValue = DE_MARKET_CODE) String consumingMarket) {
      LogUtil.logStartWithTags(PROCESS_GET_CONSTRAINTS, Map.of(
              CUSTOMER_NUMBER, CustomerAuthorizationUtils.getCustomerNumber(),
              "internalId", baumuster + nst
      ));
    log.info(
        "Entering constraints with baumuster: {}, nst: {}, configurationDate: {}, pricingDate: {}, salesLevel: {}, customer number: {}, consumingMarket: {}, validFromDate: {}, validToDate: {}",
                baumuster, nst, configurationDate, pricingDate, salesLevel,
                CustomerAuthorizationUtils.getCustomerNumber(), consumingMarket,validFromDate, validToDate);
        systemStatusService.validateSystemStatus();
        validateDateParameters(configurationDate, pricingDate, validFromDate, validToDate);
        var response = masterDataService.getConstraints(baumuster, nst, configurationDate, pricingDate, salesLevel,
            CustomerAuthorizationUtils.getCustomerNumber(), consumingMarket, validFromDate, validToDate);
      log.info("Constraints Response: {}", LoggerUtil.convertToJson(response));
      LogUtil.logEnd();
      return ResponseEntity.ok(response);
  }
    
	private void validateDateParameters(LocalDate configurationDate, LocalDate pricingDate, LocalDate validFrom,
			LocalDate validTo) {
		boolean hasConfigOrPricing = configurationDate != null || pricingDate != null;
		boolean hasDateRange = validFrom != null || validTo != null;

		if (hasConfigOrPricing && hasDateRange) {
			throw new RegularBadRequestException(
					"Please provide either a date range (validFromDate/validToDate) or configuration/pricing date. Do not provide both.");
		}

		if (!hasConfigOrPricing && !hasDateRange) {
			throw new RegularBadRequestException(
					"Please provide either configuration/pricing date or a date range (validFromDate/validToDate).");
		}
		if (hasDateRange && (validFrom == null || validTo == null)) {
			throw new RegularBadRequestException("Both validFromDate and validToDate must be provided when using date range.");
		}
		
		if (hasConfigOrPricing && (configurationDate == null || pricingDate == null)) {
			throw new RegularBadRequestException("Both configurationDate and pricingDate must be provided together.");
		}
	}
}
