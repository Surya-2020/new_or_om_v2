package com.mercedesbenz.om.common.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import java.math.BigDecimal;
import java.util.List;

import com.mercedesbenz.om.common.swagger.dto.masterdata.response.VehicleConfigurationMD;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.mercedesbenz.om.common.util.OmConstants.YYYY_MM_DD;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiV1MasterDataResponse {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "ID of the master data record", example = "586")
    private Long id;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "ID of the portfolio", example = "100288")
    private Long portfolioId;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Model name of the portfolio", example = "T-Class T 160 d standard v1.2")
    private String portfolioModelName;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "Net price of the vehicle", example = "27937.27")
    private BigDecimal netPrice;
    @Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED, description = "Fixed price of the vehicle", example = "24343.23")
    private BigDecimal fixedPrice;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, description = "Customer number of the customer related to this master data record", example = "507109")
    private String customerNumber;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern =  YYYY_MM_DD, format = "date", description = "Start date of the validity period of this record (inclusive)", example = "2024-10-15")
    private String validFrom;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern =  YYYY_MM_DD, format = "date", description = "End date of the validity period of this record (inclusive)", example = "2024-10-30")
    private String validTo;
    @Schema(description = "Details of the vehicle configuration", implementation = VehicleConfigurationMD.class)
    private VehicleConfiguration vehicleConfiguration;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Delivery location that is defined for this record", example = "AHSF2")
    private String deliveryLocation;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Details of consuming market")
    private List<TargetCountry> consumingMarket;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Discount that is applicable to the base vehicle", example = "53.0")
    private Double discountBaseVehicle;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Discount that is applicable to all rebatable codes", example = "53.0")
    private Double discountEquipment;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern =  YYYY_MM_DD, format = "date", description = "configuration date", example = "2024-10-15")
    private String configurationDate;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, pattern =  YYYY_MM_DD, format = "date", description = "pricing date", example = "2024-10-30")
    private String pricingDate;
    

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class VehicleConfiguration {
        private String createdDate;
        private String lastModifiedDate;
        private String baumuster;
        private String nationalSalesType;
        private Double vehicleBasePrice;
        private String vehicleBody;
        private String vehicleClass;
        private String vehicleModelName;
        private List<VehicleConfigurationEquipment> vehicleConfigurationEquipments;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class VehicleConfigurationEquipment {
        private Boolean mandatory;
        private String code;
        private String codeType;
        private String source;
        private String packageInformation;
        private String categoryName;
        private String subCategoryStr;
        private String name;
        private String bodyMountingWeightType;
        private Double bodyMountingWeight;
        private PriceInformation priceInformation;
        private Boolean rebatable;
        private Boolean standard;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PriceInformation {
        private Double price;
        private Double netPrice;
        private String currency;
        private List<Tax> taxes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Tax {
        private String id;
        private Double amount;
        private Double baseAmount;
        private Double charge;
        private Double rate;
        private String taxCode;
        private String taxFlag;
    }
}
