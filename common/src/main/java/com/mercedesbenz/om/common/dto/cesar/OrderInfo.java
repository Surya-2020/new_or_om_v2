package com.mercedesbenz.om.common.dto.cesar;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)
public class OrderInfo {

  private String customerOrderNumber;
  private String orderCurrencyUnit;
  private String languageKey;
  @JsonProperty(value = "CustomerSoldtoParty")
  private String customerSoldToParty;
  @JsonProperty(value = "ShiptoParty")
  private String shipToParty;
  @JsonProperty(value = "BilltoParty")
  private String billToParty;
  private String payer;
  private String vehicleUsage;
  @JsonProperty(value = "RPD")
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate rpdDate;
  @JsonProperty(value = "RPDMonth")
  private String rpdMonth;
  @JsonProperty(value = "rhdfrom")
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate rhdFrom;
  @JsonProperty(value = "rhdto")
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate rhdTo;
  @JsonProperty(value = "LAD")
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate lad;
  @JsonProperty(value = "Weightoftheadditionalinstalledequipmentkg")
  private String weightOfAdditionalEquipment;
  private String dealerOrderNumber;
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate pricingDate;

  private String commissionNumber;
  private String orderVersion;
  private String chassisNumber;
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate confirmedProductionDate;
  private String invoiceNumber;
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate invoiceDate;
  private String bodyBuilder;
  private String bodyBuilderName;
  private String regNumber;
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate regDate;
  private String primaryStatus;
  @JsonProperty(value = "IDRIndicator")
  private String idrIndicator;
  private String targetCountryCode;
  @JsonProperty(value = "TOSkey")
  private String toskey;
  @JsonProperty(value = "Targetcountrylocation")
  private String targetCountryLocation;
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate initialHandoverDate;
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate calculatedHandoverDate;
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate finalDispatchDate;
  private String errorCode;
  private String errorDescription;
  private LocalDate calculatedPlantCompletion;
  @JsonProperty(value = "PlannedFactoryreadyforDispatch")
  private LocalDate plannedFactoryDispatch;
  private String factoryOrderStatus;
  @JsonProperty(value = "Assemblystatusdate")
  private LocalDate assemblyDate;
  private LocalDate finalInspectionDate;
}
