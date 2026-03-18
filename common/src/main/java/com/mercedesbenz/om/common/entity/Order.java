package com.mercedesbenz.om.common.entity;

import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.AFAB_PROCESS_COUNT_INIT_VALUE;
import static java.util.Objects.nonNull;
import static java.util.Optional.ofNullable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.Type;

@Slf4j
@Data
@Entity
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Table(
    name = "order",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "order_external_reference_number_unique",
            columnNames = {"external_reference_number"})
    })
public class Order extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "request")
  private String request;

  @Column(name = "commission_number")
  private String number;

  @Column(name = "stock_vehicle_number")
  private String stockVehicleNumber;

  @Column(name = "ordering_market")
  private String orderingMarket;

  @Column(name = "consuming_market")
  private String consumingMarket;

  @Column(name = "plant_id")
  private String plantId;

  @Column(name = "plant_name")
  private String plantName;

  @Column(name = "is_valid")
  private Boolean isValid;

  @Column(name = "validated_on")
  private LocalDate validatedOn;

  @Column(name = "calculated_production_date_from")
  private LocalDate calculatedProductionDateFrom;

  @Column(name = "calculated_production_date_to")
  private LocalDate calculatedProductionDateTo;

  @Column(name = "external_reference_number")
  private String externalReferenceNumber;

  @Type(JsonType.class)
  @Column(name = "vehicle_configuration", columnDefinition = "json", nullable = false)
  private VehicleConfiguration vehicleConfiguration;

  @Type(JsonType.class)
  @Column(name = "vehicle_contracts", columnDefinition = "json", nullable = false)
  private VehicleContracts vehicleContracts;

  @Column(name = "comment")
  private String comment;

  @Column(name = "hinweis")
  private String hinweis;

  @Column(name = "base_vehicle_price", nullable = false)
  private BigDecimal baseVehiclePrice;

  @Column(name = "additional_options_price", nullable = false)
  private Double additionalOptionsPrice;

  @Column(name = "total_vehicle_price", nullable = false)
  private Double totalVehiclePrice;

  @Column(name = "discount_base_vehicle")
  private Double discountBaseVehicle;

  @Column(name = "discount_equipment")
  private Double discountEquipment;

  @Column(name = "net_vehicle_price")
  private BigDecimal netVehiclePrice;

  @Column(name = "requested_delivery_week", nullable = false)
  private Integer requestedDeliveryWeek;

  @Column(name = "planned_delivery_date")
  private LocalDate plannedDeliveryDate;

  @Column(name = "delta_weight")
  private Double deltaWeight = 0.0d;

  @Column(name = "changeability_date")
  private LocalDate changeabilityDate;

  @Column(name = "cancellation_date")
  private LocalDate cancellationDate;

  @Column(name = "vehicle_production_start_date")
  private LocalDate vehicleProductionStartDate;

  @Column(name = "vehicle_production_end_date")
  private LocalDate vehicleProductionEndDate;

  @Column(name = "vehicle_production_end_date_previous")
  private LocalDate vehicleProductionEndDatePrevious;

  @Column(name = "vehicle_dispatch_date")
  private LocalDate vehicleDispatchDate;

  @Column(name = "invoice_date")
  private LocalDate invoiceDate;

  @Column(name = "error_reason")
  private String errorReason;

  @Column(name = "is_leasing", nullable = false)
  private Boolean isLeasing;

  @Builder.Default
  @Column(name = "created_in_afab", nullable = false)
  private boolean createdInAfab = false;

  @Column(name = "vin")
  private String vin;

  @Column(name = "ibis_number")
  private String ibisNumber;

  @Column(name = "tos_key")
  private String tosKey;

  @Column(name = "bank_status_final")
  private String bankStatusFinal;

  @Column(name = "registration_certificate_number")
  private String registrationCertificateNumber;

  @Column(name = "registration_certificate_dispatch_date")
  private LocalDate registrationCertificateDispatchDate;

  @Column(name = "net_order_value")
  private Double netOrderValue;

  @Column(name = "pdi")
  private LocalDate pdi;

  @Column(name = "delivery_date_quota")
  private LocalDate deliveryDateQuota;

  @Column(name = "old_delivery_date_quota")
  private LocalDate oldDeliveryDateQuota;

  @Column(name = "transportation_cost")
  private Double transportationCost;

  @Column(name = "internal_comment")
  private String internalComment;

  @Column(name = "baumuster", nullable = false)
  private String baumuster;

  @Column(name = "nst", nullable = false)
  private String nst;

  @Column(name = "customer_model_name")
  private String customerModelName;

  @Column(name = "sales_reference_name")
  private String salesReferenceName;

  @Column(name = "requested_delivery_date_from", nullable = false)
  private LocalDate requestedDeliveryDateFrom;

  @Column(name = "requested_delivery_date_to", nullable = false)
  private LocalDate requestedDeliveryDateTo;

  @Column(name = "internal_comment_last_modified_date")
  private LocalDateTime internalCommentLastModifiedDate;

  @Column(name = "number_last_modified_date")
  private LocalDateTime numberLastModifiedDate;

  @Column(name = "portfolio_id")
  private Long portfolioId;

  @Column(name = "template_name")
  private String templateName;

  @Column(name = "pkw")
  private Boolean pkw;

  @Column(name = "abh_relevant")
  private Boolean abhRelevant;

  @Column(name = "bodybuilder_work_cost")
  private Double bodybuilderWorkCost;

  @Column(name = "external_order_id", unique = true)
  private String externalOrderId;

  @Type(JsonType.class)
  @Column(name = "approved_configuration", columnDefinition = "json")
  private VehicleConfiguration approvedConfig;

  @Type(JsonType.class)
  @Column(name = "init_order_configuration", columnDefinition = "json")
  private VehicleConfiguration initConfig;

  @Type(JsonBinaryType.class)
  @Column(name = "order_added_options", columnDefinition = "jsonb")
  private List<VehicleConfigurationEquipmentDto> addedOptions = new ArrayList<>();

  @Type(JsonBinaryType.class)
  @Column(name = "order_removed_options", columnDefinition = "jsonb")
  private List<VehicleConfigurationEquipmentDto> removedOptions = new ArrayList<>();

  @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, optional = false)
  @JoinColumn(
      name = "status_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "order_status_fk"))
  private OrderStatus status;

  @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, optional = false)
  @JoinColumn(
      name = "originator_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "order_originator_fk"))
  private OrderOriginator originator;

  @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
  @JoinColumn(
      name = "delivery_location_id",
      foreignKey = @ForeignKey(name = "order_delivery_location_fk"))
  private DeliveryLocation deliveryLocation;

  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(
      name = "brand_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "order_brand_fk"))
  private Brand brand;

  @Builder.Default
  @Column(name = "active", nullable = false)
  private boolean active = true;

  @Builder.Default
  @Column(name = "visible", nullable = false)
  private boolean visible = true;

  @Column(name = "planned_delivery_date_incl_leadtime")
  private LocalDate plannedDeliveryDateInclLeadtime;

  @Column(name = "belnr")
  private Long belnr;

  @Column(name = "last_time_downloaded")
  private LocalDate lastTimeDownloaded;

  @Column(name = "afab_process_count")
  private Long afabProcessCount;

  @Column(name = "deal_number")
  private String dealNumber;

  @Column(name = "invoice_no")
  private String invoiceNo;

  @Column(name = "production_number")
  private String productionNumber;

  @Column(name = "body_builder_name")
  private String bodyBuilderName;

  @Column(name = "body_builder_number")
  private String bodyBuilderNumber;

  @Column(name = "transfer_request_timestamp")
  private Instant transferRequestTimestamp;

  @Column(name = "transfer_timestamp")
  private Instant transferTimestamp;
  
  @Column(name = "amendment_timestamp")
  private Instant amendmentTimestamp;

  @Column(name = "replication_timestamp")
  private Instant replicationTimestamp;

  @Column(name = "dealer_order_number", unique = true)
  private Long dealerOrderNumber;

  @Column(name = "price_change")
  private Boolean priceChange;

  @Type(JsonType.class)
  @Column(name = "metadata", columnDefinition = "json")
  private Map<String, String> metadata;

  @Column(name = "version_number")
  private String versionNumber;
  
  @Column(name = "model_year")
  private String modelYear;

  @Column(name = "source")
  private String source;

  @Column(name = "configuration_date")
  private LocalDate configurationDate;

  @Column(name = "pricing_date")
  private LocalDate pricingDate;
  
  @Builder.Default
  @Column(name = "is_order_matched", nullable = false)
  private boolean isOrderMatched = false;

  @Column(name = "enable_price_info")
  private Boolean enablePriceInfo;

  @Column(name="transmission_failure")
  private Boolean transmissionFailure;
  
  @Column(name="is_version_mismatch_processed")
  private Boolean versionMismatchProcessed;
  
  @Column(name="is_aoc_trigger_eligible")
  private Boolean isAOCTriggerEligible;
  
  @Column(name="additional_cost")
  private Double additionalCost;
  
  @Column(name="delivery_location_name")
  private String deliveryLocationName;
  
  
  @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, optional = true)
  @JoinColumn(
   name = "order_confirmation_status_id",
   nullable = true,
   foreignKey = @ForeignKey(name = "order_confirmation_status_fk"))
  private OrderConfirmationStatus orderConfirmationStatus;
  

  @JsonIgnore
  public void deactivate() {
    this.active = Boolean.FALSE;
  }

  @PrePersist
  @JsonIgnore
  public void generateUUID() {
    if (StringUtils.isEmpty(this.externalReferenceNumber)) {
      this.externalReferenceNumber = UUID.randomUUID()
                                         .toString();
    }
  }

  @JsonIgnore
  public List<VehicleConfigurationEquipmentDto> getOptions() {
    return Optional.ofNullable(this.vehicleConfiguration)
                   .map(VehicleConfiguration::getVehicleConfigurationEquipments)
                   .orElse(Collections.emptyList());
  }

  @JsonIgnore
  public List<VehicleConfigurationEquipmentDto> getApprovedOptions() {
    return Optional.ofNullable(this.approvedConfig)
                   .isEmpty() ? Collections.emptyList()
        : Optional.ofNullable(this.approvedConfig.getVehicleConfigurationEquipments())
                  .orElse(Collections.emptyList());
  }

  @JsonIgnore
  public List<VehicleConfigurationEquipmentDto> getInitialOptions() {
    return Optional.ofNullable(this.initConfig)
                   .isEmpty() ? Collections.emptyList()
        : Optional.ofNullable(this.initConfig.getVehicleConfigurationEquipments())
                  .orElse(Collections.emptyList());
  }

  @JsonIgnore
  public List<VehicleConfigurationEquipmentDto> getRemovedOptions() {
    return Optional.ofNullable(this.removedOptions)
                   .orElse(Collections.emptyList());
  }

  @JsonIgnore
  public List<VehicleConfigurationEquipmentDto> getAddedOptions() {
    return Optional.ofNullable(this.addedOptions)
                   .orElse(Collections.emptyList());
  }

  @JsonIgnore
  public Optional<VehicleConfigurationEquipmentDto> getColorOption() {
    return this.getVehicleConfiguration()
               .getVehicleConfigurationEquipments()
               .stream()
               .filter(code -> nonNull(code.getCodeType()))
               .filter(e -> e.getCodeType()
                             .equals(COLOUR_CODE_TYPE))
               .findFirst();
  }

	@JsonIgnore
	public String getCurrency() {
		if (Objects.nonNull(this.vehicleConfiguration)
				&& Objects.nonNull(this.vehicleConfiguration.getVehicleConfigurationEquipments())) {
			Optional<String> cuurency = this.vehicleConfiguration.getVehicleConfigurationEquipments().stream()
					.filter(f -> Objects.nonNull(f.getPriceInformation()))
					.map(v -> v.getPriceInformation().getCurrency()).findFirst();
			if (cuurency.isPresent()) {
				return cuurency.get();
			}
		}
		return null;
	}

  @JsonIgnore
  public boolean getCreatedInAfab() {
    return this.createdInAfab;
  }

  @JsonIgnore
  public void incrementAfabProcessCount() {
    long previousCount = ofNullable(this.afabProcessCount)
        .orElse(AFAB_PROCESS_COUNT_INIT_VALUE);
    this.afabProcessCount = ++previousCount;
    log.info("Incremented AFAB process count to {} for order with number: {}",
        this.afabProcessCount, this.number);
  }
}
