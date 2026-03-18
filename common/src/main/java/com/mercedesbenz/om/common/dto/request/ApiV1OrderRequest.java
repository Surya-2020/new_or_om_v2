package com.mercedesbenz.om.common.dto.request;

import static com.mercedesbenz.om.common.util.OmConstants.DEFAULT_LANGUAGE;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mercedesbenz.om.common.dto.ConfigurationStatus;
import com.mercedesbenz.om.common.dto.OrderDeliveryLocation;
import com.mercedesbenz.om.common.dto.OrderOriginatorDto;
import com.mercedesbenz.om.common.dto.OrderStatusDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.swagger.dto.order.request.VehicleConfigurationORequest;
import com.mercedesbenz.om.common.swagger.dto.order.request.VehicleContractsORequest;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiV1OrderRequest {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Determines the id of portfolio", example = "100037")
    @NotNull
    private Long portfolioId;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, defaultValue = "en", description = "Language of the market. Default value is en.", example = "en")
    @Builder.Default
    private String language = DEFAULT_LANGUAGE;
    @Hidden
    private String orderNumber;
    @Hidden
    private String orderingMarket;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, maxLength = 255, defaultValue = "080", description = "Determines the market where the vehicle is supposed to be delivered. Default value is 080.", example = "080")
    private String consumingMarket;
    /*
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate requestedProductionDateFrom;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate requestedProductionDateTo;
    */
    @Hidden
    private String plantId;
    @Hidden
    private Boolean orderIsValid;
    @Hidden
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate validatedOn;
    @Hidden
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate calculatedProductionDateFrom;
    @Hidden
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate calculatedProductionDateTo;
    @Hidden
    private OrderOriginatorDto orderOriginator;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "External reference of this order provided by the API consumer", example = "ext2125180461")
    private String externalReferenceNumber;
    @Hidden
    private OrderStatusDto orderStatus;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains the characteristics of the ordered vehicle", implementation = VehicleConfigurationORequest.class)
    @NotNull
    @Valid
    private VehicleConfiguration vehicleConfiguration;
    @Hidden
    private ConfigurationStatus configurationStatus;
    @Hidden
    private String vin;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, defaultValue = "false", description = "Indicates if the vehicle is to be leased or not. Default value is false.", example = "true")
    private Boolean isLeasing;

    @Hidden
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonProperty("TBBAssemblyStart")
    private LocalDate tbbaAssemblyStart;

    @Hidden
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonProperty("TBBAssemblyFinalOk")
    private LocalDate tbbaAssemblyFinalOk;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains data about the sales contract conditions", implementation = VehicleContractsORequest.class)
    @Valid
    private VehicleContracts vehicleContracts;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains information about the delivery location")
    @NotNull
    @Valid
    private OrderDeliveryLocation deliveryLocation;
    @Hidden
    private String comment;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains the base price of the vehicle without additional options.", example = "40000.00")
    @NotNull
    private Double baseVehiclePrice;
    @Hidden
    private Double additionalOptionsPrice;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains the undiscounted price of the final configuration.", example = "45678.90")
    @NotNull
    private Double totalVehiclePrice;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains the delta weight of the vehicle.", example = "1500.0")
    @NotNull
    private Double deltaWeight;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "Indicated the requested delivery week. Defaults based on requested delivery date to.", example = "30")
    private Integer requestedDeliveryWeek;
    @Hidden
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate plannedDeliveryDate;
    @Hidden
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate changeabilityDate;
    @Hidden
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate cancellationDate;
    @Hidden
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate vehicleProductionStartDate;
    @Hidden
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate vehicleProductionEndDate;
    @Hidden
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate vehicleDispatchDate;
}
