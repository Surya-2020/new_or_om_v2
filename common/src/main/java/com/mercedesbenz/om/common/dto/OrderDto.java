package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mercedesbenz.om.common.dto.base.AuditableDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.util.OmConstants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto extends AuditableDto {
    private Long id;
    private String request;
    private String number;
    private String orderingMarket;
    private String consumingMarket;
    private String plantId;
    private Boolean isValid;
    private String validatedOn;
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate calculatedProductionDateFrom;
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate calculatedProductionDateTo;
    private String externalReferenceNumber;
    private VehicleConfiguration vehicleConfiguration;
    private VehicleContracts vehicleContracts;
    private String comment;
    private Double baseVehiclePrice;
    private Double additionalOptionsPrice;
    private Double totalVehiclePrice;
    private Double discountBaseVehicle;
    private Double discountEquipment;
    private Double netVehiclePrice;
    private Integer requestedDeliveryWeek;
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate plannedDeliveryDate;
    private Double deltaWeight;
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate changeabilityDate;
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate cancellationDate;
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate vehicleProductionStartDate;
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate vehicleProductionEndDate;
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate vehicleDispatchDate;
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate invoiceDate;
    private String errorReason;
    private Boolean isLeasing;
    private String vin;
    private String hinweis;
    private OrderStatusDto status;
    private OrderOriginatorDto originator;
    private DeliveryLocation deliveryLocation;
    private BrandDto brand;
    private Boolean active;
    private String tosKey;
    private String internalComment;
    private String baumuster;
    private String nst;
    private String customerModelName;
    private String salesReferenceName;
    private LocalDate requestedDeliveryDateFrom;
    private LocalDate requestedDeliveryDateTo;
}
