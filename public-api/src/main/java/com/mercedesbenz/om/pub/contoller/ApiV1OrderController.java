package com.mercedesbenz.om.pub.contoller;

import static com.mercedesbenz.om.common.util.OmConstants.*;
import static java.lang.Boolean.TRUE;

import com.mercedesbenz.om.common.dto.error.ErrorDto;
import com.mercedesbenz.om.common.dto.page.PageableResponse;
import com.mercedesbenz.om.common.dto.request.ApiV1OrderRequest;
import com.mercedesbenz.om.common.dto.response.ApiV1OrderResponse;
import com.mercedesbenz.om.common.exception.SystemDownException;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.common.swagger.error.*;
import com.mercedesbenz.om.common.util.CustomerAuthorizationUtils;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.common.swagger.paginated.ApiV1OrderResponseSwagger;
import com.mercedesbenz.om.pub.util.LoggerUtil;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(
    path = "/api/v1/order",
    consumes = MediaType.APPLICATION_JSON_VALUE,
    produces = MediaType.APPLICATION_JSON_VALUE
)
public record ApiV1OrderController(OrderService orderService, SystemStatusService systemStatusService) {
    private static final String CUSTOMER_NUMBER = "customerNumber";
    private static final String SUB_PROCESS = "subProcess";

    @Operation(summary = "Get Order Details",
            description = "This endpoint is used to request detail information on existing orders of the requesting API customer.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "List of orders returned successfully",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ApiV1OrderResponseSwagger.class))
                    )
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
                            schema = @Schema(implementation = GetOrderByNumber404.class))
            ),
            @ApiResponse(responseCode = "500",
                    description = "Internal system error arising in the OR backend ==> refer to message tag in response for further details.",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class))
            )
    })
  @GetMapping
  public ResponseEntity<PageableResponse<ApiV1OrderResponse>> findAllByExternalReferenceNumber(
            @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, defaultValue = "1", description = "page of paginated data. Default value is 1.")) @RequestParam(defaultValue = "1") int page,
            @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, defaultValue = "100", description = "page size of paginated data. Default value is 100.")) @RequestParam(defaultValue = "100") int pageSize,
            @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, defaultValue = "number", description = "sorting criteria field. Default value is number.")) @RequestParam(defaultValue = "number") String sort,
            @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, defaultValue = "asc", description = "sorting order. Default value is asc")) @RequestParam(defaultValue = "asc") String direction,
            @Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "external reference number to fetch records"))@RequestParam(required = false) String externalReferenceNumber) {
    LogUtil.logStartWithTags(PROCESS_GET_ORDER, Map.of(
            CUSTOMER_NUMBER, CustomerAuthorizationUtils.getCustomerNumber(),
            SUB_PROCESS, "ALL",
            "externalReferenceNumber", externalReferenceNumber
    ));
    log.info("Entering find by externalReferenceNumber: {}, page: {}, pageSize, : {}, sort: {}, direction: {}", externalReferenceNumber, page, pageSize, sort, direction);
    var response = orderService.findAllByExternalReferenceNumberAndVisible(externalReferenceNumber, TRUE,
            CustomerAuthorizationUtils.getCustomerNumber(),
            page, pageSize, sort, direction);
    LogUtil.logEnd();
    return ResponseEntity.ok(
        new PageableResponse<>(response.map(OrderMapper.INSTANCE::toResponse)));
  }

    @Operation(summary = "Get Order Details By Commission Number",
            description = "This endpoint is used to request detail information on an existing order based on commission number which is a mandatory path parameter.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Order returned successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiV1OrderResponse.class)
                    )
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
                            schema = @Schema(implementation = GetOrderByNumber404.class))
            ),
            @ApiResponse(responseCode = "500",
                    description = "Internal system error arising in the OR backend ==> refer to message tag in response for further details.",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class))
            )
    })
  @GetMapping("/{orderNumber}")
  public ResponseEntity<ApiV1OrderResponse> findByNumber(
      @PathVariable("orderNumber") String number) {
    LogUtil.logStartWithTags(PROCESS_GET_ORDER, Map.of(
            CUSTOMER_NUMBER, CustomerAuthorizationUtils.getCustomerNumber(),
            SUB_PROCESS, "ByNumber",
            "commissionNumber", number
    ));
    log.info("Entering find by order number: {}", number);
    var order = orderService.findByNumberAndVisible(number, CustomerAuthorizationUtils.getCustomerNumber(), TRUE);
    var response = OrderMapper.INSTANCE.toResponse(order);
    LogUtil.logEnd();
    return ResponseEntity.ok(response);
  }

    @Operation(summary = "Create Order",
            description = "This endpoint is used to create a new order. In case an order already exists with the same externalReferenceNumber and status of either Not Buildable or Invalid Order, this POST call can also be used for an update.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Order returned successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiV1OrderResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400",
                    description = "Bad request ==> refer to message tag in response for further details",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Order400.class))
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
                            schema = @Schema(implementation = Order404.class))
            ),
            @ApiResponse(responseCode = "500",
                    description = "Request must contain contract party id or internal system error arising in the OR backend ==> refer to message tag in response for further details.",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Order500.class))
            )
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Request body",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = ApiV1OrderRequest.class))
            )
    )
  @PostMapping
  public ResponseEntity<ApiV1OrderResponse> create(
      @RequestBody @Valid ApiV1OrderRequest request) {
    LogUtil.logStartWithTags(PROCESS_GENERIC_ORDER, Map.of(
            CUSTOMER_NUMBER, CustomerAuthorizationUtils.getCustomerNumber(),
            "externalReferenceNumber", request.getExternalReferenceNumber(),
            SUB_PROCESS, "CREATE"
    ));
    log.info("Entering Create with Order Request: {}", LoggerUtil.convertToJson(request));
    systemStatusService.validateSystemStatus();
    var order = orderService.create(CustomerAuthorizationUtils.getCustomerNumber(), request);
    var response = OrderMapper.INSTANCE.toResponse(order);
    log.info("Order Response: {}", LoggerUtil.convertToJson(response));
    LogUtil.logEnd();
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  /**
   * For temporary purposes
   */
  @Hidden
  @PutMapping("/update-sixt-orders")
  public ResponseEntity<Void> updateSixtOrder(@RequestBody(required = false) Object requestBody) {
    log.info("Entering update Sixt orders with color codes");
    orderService.updateSixtOrdersWithColorCodes();
    log.info("Orders were updated successfully");
    return ResponseEntity.noContent()
                         .build();
  }

  @Hidden
  @GetMapping("/copy-configuration-sixt-orders")
  public ResponseEntity<String> copyConfigurationForSixtOrders(
      @RequestParam String commissionNumberFrom,
      @RequestParam String commissionNumberTo) {
    log.info("Entering copy configuration for Sixt orders");
    orderService.copyConfigurationForSixtOrders(commissionNumberFrom, commissionNumberTo);
    log.info("Orders were updated successfully");
    return ResponseEntity.ok("copy-configuration-sixt-orders done");
  }

  @Operation(summary = "Get All Orders with Status Change",
          description = "This endpoint retrieves a list of all orders that had a status change, including the new status for the customer.")
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200",
                  description = "List of orders returned successfully",
                  content = @Content(mediaType = "application/json",
                          array = @ArraySchema(schema = @Schema(implementation = ApiV1OrderResponse.class))
                  )
          ),
          @ApiResponse(responseCode = "401",
                  description = "Not authorized to query respective master data, e.g. due to missing/incorrect client certificate or x-api-key",
                  content = @Content
          ),
          @ApiResponse(responseCode = "403",
                  description = "Missing or incorrect OAUTH 2.0 token",
                  content = @Content
          ),
          @ApiResponse(responseCode = "500",
                  description = "Internal system error arising in the OR backend ==> refer to message tag in response for further details.",
                  content = @Content(mediaType = "application/json",
                          schema = @Schema(implementation = ErrorDto.class))
          )
  })
  @GetMapping("/config-change")
  public ResponseEntity<List<ApiV1OrderResponse>> getAllOrdersWithStatusOrange() {
      LogUtil.logStartWithTags(PROCESS_GET_ORDER, Map.of(
              CUSTOMER_NUMBER, CustomerAuthorizationUtils.getCustomerNumber(),
              SUB_PROCESS, "CONFIG_CHANGE"
      ));
      log.info("Entering getAllOrdersWithStatusOrange");
      var response = orderService.getAllOrdersWithStatusOrange(CustomerAuthorizationUtils.getCustomerNumber());
      LogUtil.logEnd();
      return ResponseEntity.ok(OrderMapper.INSTANCE.toResponse(response));
  }

  @Operation(summary = "Update Change Order Status by Commission Number",
          description = "This endpoint updates the status of an order identified by its commission number which is a mandatory path parameter.")
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200",
                  description = "Order status updated successfully",
                  content = @Content
          ),
          @ApiResponse(responseCode = "400",
                  description = "Bad request ==> refer to message tag in response for further details",
                  content = @Content(mediaType = "application/json",
                          schema = @Schema(implementation = ChangeOrderStatusByNumber400.class))
          ),
          @ApiResponse(responseCode = "401",
                  description = "Not authorized to query respective master data, e.g. due to missing/incorrect client certificate or x-api-key",
                  content = @Content
          ),
          @ApiResponse(responseCode = "403",
                  description = "Missing or incorrect OAUTH 2.0 token",
                  content = @Content
          ),
          @ApiResponse(responseCode = "500",
                  description = "Internal system error arising in the OR backend ==> refer to message tag in response for further details.",
                  content = @Content(mediaType = "application/json",
                          schema = @Schema(implementation = ErrorDto.class))
          )
  })
  @PutMapping("/config-change/{commissionNumber}")
  public void updateOrangeOrderStatusByCommissionNumber(@Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "commission number for order status update")) @PathVariable String commissionNumber) {
      LogUtil.logStartWithTags(PROCESS_UPDATE_ORDER, Map.of(
              CUSTOMER_NUMBER, CustomerAuthorizationUtils.getCustomerNumber(),
              SUB_PROCESS, "ByNumber",
              "commissionNumber", commissionNumber
      ));
      log.info("Entering updateOrangeOrderStatusByCommissionNumber with commission number: {}", commissionNumber);
      orderService.updateOrangeOrderStatusByCommissionNumber(commissionNumber, CustomerAuthorizationUtils.getCustomerNumber());
      LogUtil.logEnd();
  }

  @Operation(summary = "Bulk Update Change Order Status",
          description = "This endpoint updates the status of multiple orders in bulk. This endpoint requires a set of commission numbers in the request body. If no commission numbers are provided, all orders with status 'Orange' for the retrieved customer number will be updated.")
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200",
                  description = "Bulk update completed successfully",
                  content = @Content
          ),
          @ApiResponse(responseCode = "401",
                  description = "Not authorized to query respective master data, e.g. due to missing/incorrect client certificate or x-api-key",
                  content = @Content
          ),
          @ApiResponse(responseCode = "403",
                  description = "Missing or incorrect OAUTH 2.0 token",
                  content = @Content
          ),
          @ApiResponse(responseCode = "500",
                  description = "Internal system error arising in the OR backend ==> refer to message tag in response for further details.",
                  content = @Content(mediaType = "application/json",
                          schema = @Schema(implementation = ErrorDto.class))
          )
  })
  @io.swagger.v3.oas.annotations.parameters.RequestBody(
          description = "Request body",
          content = @Content(
                  mediaType = "application/json",
                  array = @ArraySchema(schema = @Schema(implementation = String.class))
          )
  )
    @PutMapping("/config-change/bulk")
    public void updateOrangeOrdersStatus(@Parameter(schema = @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "list of commission numbers for bulk update")) @RequestBody(required = false) Set<String> commissionNumbers) {
        LogUtil.logStartWithTags(PROCESS_UPDATE_ORDER, Map.of(
                CUSTOMER_NUMBER, CustomerAuthorizationUtils.getCustomerNumber(),
                SUB_PROCESS, "ByBulk"
        ));
        log.info("Entering updateOrangeOrdersStatus with commissionNumbers: {}", commissionNumbers);
        orderService.updateOrangeOrdersStatus(commissionNumbers, CustomerAuthorizationUtils.getCustomerNumber());
        LogUtil.logEnd();
    }

}
