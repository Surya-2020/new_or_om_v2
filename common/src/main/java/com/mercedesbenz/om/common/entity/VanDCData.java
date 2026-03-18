package com.mercedesbenz.om.common.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mercedesbenz.om.common.dto.vandc.ActionArray;
import com.mercedesbenz.om.common.dto.vandc.AfabMessage;
import com.mercedesbenz.om.common.dto.vandc.InvoiceDto;
import com.mercedesbenz.om.common.dto.vandc.OrderConfigEquipment;
import com.mercedesbenz.om.common.dto.vandc.OrderDto;
import com.mercedesbenz.om.common.dto.vandc.TranspSecData193;
import com.mercedesbenz.om.common.dto.vandc.TransportCostData;
import com.mercedesbenz.om.common.entity.base.Auditable;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "vandc_data")
public class VanDCData extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(name = "baumuster", nullable = false)
  private String baumuster;
  @Type(JsonType.class)
  @Column(name = "orderConfigEquipment", columnDefinition = "json")
  private List<OrderConfigEquipment> orderConfigEquipments;
  @Column(name = "confirmed_production_date")
  private String confirmedProductionDate;
  @Column(name = "good_will_flag")
  private String goodWillFlag;
  @Column(name = "total_quantity")
  private String totalQuantity;
  @Column(name = "forecast_model_type_quantity")
  private String forecastModelTypeQuantity;
  @Column(name = "plant_id")
  private String plantID;
  @Column(name = "order_status")
  private String orderStatus;
  @Type(JsonType.class)
  @Column(name = "orderdto", columnDefinition = "json")
  private OrderDto orderdto;
  @Type(JsonType.class)
  @Column(name = "invoice", columnDefinition = "json")
  private InvoiceDto invoice;
  @Column(name = "assignment_country")
  public String assignmentCountry;
  @Column(name = "modification_period")
  private String modificationPeriod;
  @Column(name = "model_year")
  private String modelYear;
  @Column(name = "modelkeys_vehicle_type")
  private String modelkeysVehicleType;
  @Column(name = "debtors_bank_account")
  private String debtorsBankAccount;
  @Column(name = "delivery_date_flag")
  private String deliveryDateFlag;
  @Column(name = "volume_discount_number")
  private String volumeDiscountNumber;
  @Column(name = "sales_area")
  private String salesArea;
  @Column(name = "delivery_method")
  private String deliveryMethod;
  @Column(name = "pre_owner_type")
  private String preOwnerType;
  @Column(name = "currency_id")
  private String currencyId;
  @Column(name = "action_costs1")
  private String actionCosts1;
  @Column(name = "action_item1")
  private String actionItem1;
  @Column(name = "funding_type")
  private String fundingType;
  @Column(name = "customer_type")
  private String customerType;
  @Column(name = "lkz_delivery_id")
  private String lkzDeliveryId;
  @Column(name = "transportation_id")
  private String transportationId;
  @Column(name = "tos_key")
  private String tosKey;
  @Column(name = "order_confirmation_lock")
  private String orderConfirmationLock;
  @Column(name = "change_dispositive_prod_date")
  public String changeDispositiveProdDate;
  @Column(name = "latest_creation_invoice_date")
  public String latestCreationInvoiceDate;
  @Column(name = "assembly_status_date")
  public String assemblyStatusDate;
  @Column(name = "businessdata_vehicle_type")
  private String businessdataVehicleType;
  @Column(name = "seller_assignment_contract_company")
  private String sellerAssignmentContractCompany;
  @Column(name = "production_demand_date")
  private String productionDemandDate;
  @Column(name = "production_complete_date")
  private String productionCompleteDate;
  @Column(name = "delivery_period")
  private String deliveryPeriod;
  @Column(name = "factory_delivery_start_date")
  public String factoryDeliveryStartDate;
  @Column(name = "overall_delivery_date")
  private String overallDeliveryDate;
  @Column(name = "payment_terms")
  private String paymentTerms;
  @Column(name = "vehicle_group")
  private String vehicleGroup;
  @Column(name = "list_price_gross")
  private String listPriceGross;
  @Column(name = "vat")
  private String vat;
  @Column(name = "total_delivered_inprovisioning_working_day")
  private String totalDeliveredInProvisioningWorkingDay;
  @Column(name = "total_delivery_date_calculated")
  private String totalDeliveryDateCalculated;
  @Column(name = "shipping_time")
  private String shippingTime;
  @Column(name = "order_intake_date_productive")
  private String orderIntakeDateProductive;
  @Column(name = "flag_for_prio")
  private String flagForPRIO;
  @Column(name = "total_bodymounting_weight_type")
  private String totalBodymountingWeightType;
  @Column(name = "total_bodymounting_weight")
  public String totalBodymountingWeight;
  @Column(name = "production_number")
  public String productionNumber;
  @Column(name = "not_amendable")
  private String notAmendable;
  @Column(name = "commission_number")
  private String commissionNumber;
  @Type(JsonType.class)
  @Column(name = "action_array", columnDefinition = "json")
  private List<ActionArray> actionArray;
  @Column(name = "objectident")
  private String objectIdent;
  @Column(name = "national_sales_type")
  private String nationalSalesType;
  @Column(name = "national_sales_type_flag")
  private String nationalSalesTypeFlag;
  @Type(JsonType.class)
  @Column(name = "transpsec_data_193", columnDefinition = "json")
  private List<TranspSecData193> transpsecData193;
  @Type(JsonType.class)
  @Column(name = "afab_message", columnDefinition = "json")
  private List<AfabMessage> afabMessages;
  @Column(name = "ordering_market")
  private String orderingMarket;
  @Column(name = "order_value_ex_tax")
  private String orderValueExTax;
  @Column(name = "requested_delivery_date_from")
  private String requestedDeliveryDateFrom;
  @Column(name = "requested_delivery_date_to")
  private String requestedDeliveryDateTo;
  @Column(name = "offer_classification")
  private String offerClassification;
  @Column(name = "takeover_date")
  private String takeoverDate;
  @Column(name = "vehicle_reg_document_no")
  private String vehicleRegDocumentNo;
  @Column(name = "vehicle_reg_document_sent_date")
  private String vehicleRegDocumentSentDate;
  @Column(name = "dcb_leasing_state")
  private String dcbLeasingState;
  @Column(name = "vin")
  private String vin;
  @Type(JsonType.class)
  @Column(name = "transport_cost_data", columnDefinition = "json")
  private List<TransportCostData> transportCostData;
  @Column(name = "paint")
  private String paint;
  @Column(name = "workbox")
  private String workbox;
  @Column(name = "booking")
  private String booking;
  @Column(name = "return_code")
  private String returnCode;
  @Column(name = "version_number")
  private String versionNumber;
  @Column(name = "confirmed_production_month")
  private String confirmedProductionMonth;
  @Column(name = "language_code")
  private String languageCode;
  @Column(name = "customer_number")
  private String customerNumber;
  @Column(name = "consuming_market")
  private String consumingMarket;
  @Column(name = "dispositive_equals_productive")
  private Boolean dispositiveEqualsProductive;
  @Column(name = "next_available_handover_date")
  private String nextAvailableHandoverDate;
  @Column(name = "source")
  private String source;
  @Builder.Default
  @Column(name = "is_valid_customer", nullable = false)
  private boolean isValidCustomer = true;
  @Column(name="ignore_message")
  private Boolean ignoreMessage;
  @Column(name = "annulment")
  private String annulment;
  
}
