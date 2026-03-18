package com.mercedesbenz.om.common.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import jakarta.validation.Valid;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderData {
    private String orderId;
    private Long dataCatalogId;
    private String externalOrderId;
    private String version;
    private String baumuster;
    private String nationalSalesType;
    private String customerModelDescription;
    private String salesReferenceName;
    private String vehicleTypeCode;
    private String requestedCustomerDeliveryDateFrom;
    private String requestedCustomerDeliveryDateTo;
    private String pricingCountry;
    private String consumingCountry;
    @Valid
    @JacksonXmlProperty(localName = "baseVehicleOption")
    @JacksonXmlElementWrapper(localName = "baseVehicleOptions")
    private List<BaseVehicleOption> baseVehicleOptions;
    @JacksonXmlProperty(localName = "additionalOption")
    @JacksonXmlElementWrapper(localName = "additionalOptions")
    private List<AdditionalOption> additionalOptions;
    private PriceInformation price;
    private Status status;
    private String chassisNo;
    private String estimatedDeliveryMonth;
    private String estimatedDeliveryDate;
    private String contractualAmendmentsDueDateOfSpecificsExclBaumuster;
    private String contractualAmendmentsDueDateOfNonCriticalSpecifics;
}

