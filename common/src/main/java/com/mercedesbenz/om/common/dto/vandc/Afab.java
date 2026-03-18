package com.mercedesbenz.om.common.dto.vandc;

import static java.util.Objects.nonNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;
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
public class Afab {

  @SerializedName("GoodwillFlag")
  private String goodwillFlag;
  @SerializedName("TotalQuantity")
  private String totalQuantity;
  @SerializedName("ForecastModelTypeQuantity")
  private String forecastModelTypeQuantity;
  private String plantID;
  private String orderStatus;
  private OrderDto order;
  private InvoiceDto invoice;
  private String invoiceNo;
  private String actualInvoiceDate;
  @SerializedName("AssignmentCountry")
  private String assignmentCountry;
  @SerializedName("ModificationPeriod")
  private String modificationPeriod;
  @SerializedName("ModelYear")
  private String modelYear;
  @SerializedName("ModelKeys")
  private ModelKeys modelKeys;
  private String debtorsBankAccount;
  private String deliveryDateFlag;
  @SerializedName("VolumeDiscountNumber")
  private String volumeDiscountNumber;
  @SerializedName("SalesArea")
  private String salesArea;
  private String deliveryMethod;
  @SerializedName("PreownerType")
  private String preOwnerType;
  @SerializedName("CurrencyId")
  private String currencyId;
  @SerializedName("ActionCosts1")
  private String actionCosts1;
  @SerializedName("ActionItem1")
  private String actionItem1;
  @SerializedName("FundingType")
  private String fundingType;
  @SerializedName("CustomerType")
  private String customerType;
  @SerializedName("LKZ")
  private LKZ lkz;
  @SerializedName("TransportationId")
  private String transportationId;
  @SerializedName("TOSKey")
  private String tosKey;
  @SerializedName("OrderConfirmationLock")
  private String orderConfirmationLock;
  private String changeDispositiveProdDate;
  @SerializedName("LatestCreationInvoiceDate")
  private String latestCreationInvoiceDate;
  @SerializedName("AssemblyStatusDate")
  private String assemblyStatusDate;
  @SerializedName("ProductionCompleteDate")
  private String productionCompleteDate;
  @SerializedName("productionCompleteDate")
  private String productionCompleteDateVanbdi;
  @SerializedName("BusinessData")
  private BusinessData businessData;
  private String sellerAssignmentContractCompany;
  @SerializedName("ProductionDemandDate")
  private String productionDemandDate;
  @SerializedName("DeliveryPeriod")
  private String deliveryPeriod;
  @SerializedName("deliveryPeriod")
  private String deliveryPeriodVanbdi;
  @SerializedName("FactoryDeliveryStartDate")
  private String factoryDeliveryStartDate;
  @SerializedName("factoryDeliveryStartDate")
  private String factoryDeliveryStartDateVanbdi;
  @SerializedName("OverallDeliveryDate")
  private String overallDeliveryDate;
  private String paymentTerms;
  private String vehicleGroup;
  @SerializedName("listpriceGross")
  private String listPriceGross;
  @SerializedName("VAT")
  private String vat;
  private String totalDeliveredInProvisioningWorkingDay;
  private String totalDeliveryDateCalculated;
  private String shippingTime;
  private String orderIntakeDateProductive;
  private String flagForPRIO;
  private String totalBodymountingWeightType;
  private String totalBodymountingWeight;
  private String productionNumber;
  private String notAmendable;
  private String commissionNumber;
  private List<ActionArray> actionArray;
  private String objectIdent;
  private String nationalSalesType;
  private String nationalSalesTypeFlag;
  @SerializedName("TranspSec_Data_193")
  private List<TranspSecData193> transpSecData193;
  private String orderingMarket;
  private String orderValueExTax;
  private String requestedDeliveryDateFrom;
  private String requestedDeliveryDateTo;
  @SerializedName("OfferClassification")
  private String offerClassification;
  @SerializedName("TakeoverDate")
  private String takeoverDate;
  @SerializedName("takeoverDate")
  private String takeoverDateVanbdi;
  private String vehicleRegDocumentNo;
  private String vehicleRegDocumentSentDate;
  @SerializedName("DCBLeasingState")
  private String dcbLeasingState;
  private String paint;
  @SerializedName("VINVehicleID")
  private String vin;
  @SerializedName("TranspCost_Data_551")
  private List<TransportCostData> transpCostData551;
  private String command;
  private String statusBPP;
  private String statusMPP;
  private String workbox;
  private String booking;
  private String returnCode;
  private String versionNumber;
  private String confirmedProductionMonth;
  private String languageCode;
  @SerializedName("AFABMessage")
  private List<AfabMessage> afabMessages;
  private String customerNumber;
  private String consumingMarket;
  private boolean dispositiveEqualsProductive;
  private String nextAvailableHandoverDate;
  private String reject;
  private String annulment;
  private String plantManual;
 

  @JsonIgnore
  public String getCustomerLocationName() {
    return nonNull(invoice) ? invoice.getCustomerLocation() : null;
  }
}
