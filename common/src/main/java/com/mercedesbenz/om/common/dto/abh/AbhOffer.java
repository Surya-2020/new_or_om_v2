package com.mercedesbenz.om.common.dto.abh;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mercedesbenz.om.common.util.OmConstants;
import lombok.Data;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AbhOffer {

    @JsonProperty("date")
    private ZonedDateTime date;

    @JsonProperty("bbOfferNumber")
    private String bbOfferNumber;

    @JsonProperty("documents")
    private List<AbhDocuments> documents;

    @JsonProperty("price")
    private int price;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("additionalCosts")
    private int additionalCosts;

    @JsonProperty("totalPrice")
    private int totalPrice;

    @JsonProperty("discountable")
    private boolean discountable;

    @JsonProperty("salesLevel")
    private String salesLevel;

    @JsonProperty("moddingTime")
    private int moddingTime;

    @JsonProperty("validityTime")
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate validityTime;

    @JsonProperty("priceValidTill")
    @JsonFormat(pattern = OmConstants.YYYY_MM_DD)
    private LocalDate priceValidTill;

    @JsonProperty("productGroupKey")
    private String productGroupKey;

    @JsonProperty("productGroupName")
    private String productGroupName;

    @JsonProperty("vehiclebodyTypeKey")
    private String vehiclebodyTypeKey;

    @JsonProperty("vehiclebodyTypeName")
    private String vehiclebodyTypeName;

    @JsonProperty("primeContractorshipType")
    private String primeContractorshipType;

    @JsonProperty("warrantyTransfer")
    private int warrantyTransfer;

    @JsonProperty("moddingWeight")
    private String moddingWeight;

    @JsonProperty("moddingCenterOfGravity")
    private int moddingCenterOfGravity;

    @JsonProperty("wltp")
    private AbhWltp wltp;
}
