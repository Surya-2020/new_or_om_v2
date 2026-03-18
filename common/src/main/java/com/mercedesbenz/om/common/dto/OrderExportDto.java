package com.mercedesbenz.om.common.dto;

import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static java.util.Objects.nonNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.enumerated.Color;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class OrderExportDto {

	private Long id;
	private ZonedDateTime createdDate;
	private String dealNumber;
	private String externalOrderId;
	private String number;
	private String baumuster;
	private String nst;
	private Long portfolioId;
	private String customerModelName;
	private String templateName;
	private LocalDate changeabilityDate;
	private LocalDate cancellationDate;
	private LocalDate calculatedProductionDateTo;
	private LocalDate requestedDeliveryDateFrom;
	private LocalDate requestedDeliveryDateTo;
	private LocalDate invoiceDate;
	private String invoiceNo;
	private ZonedDateTime lastModifiedDate;
	private Object vehicleConfiguration;
	private Color color;
	private String description;
	private Color externalColor;
	private String externalDescription;
	private Object initConfig;
	private Object addedOptions;
	private Object removedOptions;
	private Double deltaWeight;
	private String consumingMarket;
	private String targetCountry;
	private String orderingMarket;
	private String pricingCountry;
	private Double discountBaseVehicle;
	private Double discountEquipment;
	private BigDecimal baseVehiclePrice;
	private Double additionalOptionsPrice;
	private Double bodybuilderWorkCost;
	private Double totalVehiclePrice;
	private BigDecimal netVehiclePrice;
	private Double netOrderValue;
	private Double transportationCost;
	private String tosKey;
	private String name;
	private String vin;
	private LocalDate plannedDeliveryDate;
	private LocalDate plannedDeliveryDateInclLeadtime;
	private LocalDate deliveryDateQuota;
	private String plantId;
	private String plantName;
	private String productionNumber;
	private LocalDate vehicleProductionStartDate;
	private LocalDate vehicleProductionEndDate;
	private LocalDate vehicleDispatchDate;
	private LocalDate pdi;
	private String bankStatusFinal;
	private String registrationCertificateNumber;
	private LocalDate registrationCertificateDispatchDate;
	private Boolean isLeasing;
	private String errorReason;
	private String comment;
	private String internalComment;
	private String ibisNumber;
	private String request;
	
	public VehicleConfiguration getVehicleConfiguration() {
		if (this.vehicleConfiguration instanceof String) {
			try {
				return new ObjectMapper().readValue((String) this.vehicleConfiguration, VehicleConfiguration.class);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return (VehicleConfiguration) this.vehicleConfiguration;
	}

	public VehicleConfiguration getInitConfig() {
		if (this.initConfig instanceof String) {
			try {
				return new ObjectMapper().readValue((String) this.initConfig, VehicleConfiguration.class);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return (VehicleConfiguration) this.initConfig;
	}

	@SuppressWarnings("unchecked")
	public List<VehicleConfigurationEquipmentDto> getAddedOptions() {
		if (this.addedOptions instanceof String) {
			try {
				return new ObjectMapper().readValue((String) this.addedOptions,
						new TypeReference<List<VehicleConfigurationEquipmentDto>>() {
						});
			} catch (Exception e) {
				 log.error(" addedoptions not found");
				 return Collections.emptyList();
			}
		}
		return this.addedOptions != null 
				?  (List<VehicleConfigurationEquipmentDto>) this.addedOptions
				: Collections.emptyList();
	}

	@SuppressWarnings("unchecked")
	public List<VehicleConfigurationEquipmentDto> getRemovedOptions() {
		if (this.removedOptions instanceof String) {
			try {
				return new ObjectMapper().readValue((String) this.removedOptions,
						new TypeReference<List<VehicleConfigurationEquipmentDto>>() {
						});
			} catch (Exception e) {
				log.error(" removedoptions not found");
				return Collections.emptyList();
			}
		}
		return this.removedOptions !=null 
				?  (List<VehicleConfigurationEquipmentDto>) this.removedOptions
				: Collections.emptyList();
	}

	@JsonIgnore
	public Optional<VehicleConfigurationEquipmentDto> getColorOption() {
		return this.getVehicleConfiguration().getVehicleConfigurationEquipments().stream()
				.filter(code -> nonNull(code.getCodeType())).filter(e -> e.getCodeType().equals(COLOUR_CODE_TYPE))
				.findFirst();
	}

	@JsonIgnore
	public List<VehicleConfigurationEquipmentDto> getOptions() {
		return Optional.ofNullable(this.getVehicleConfiguration())
				.map(VehicleConfiguration::getVehicleConfigurationEquipments).orElse(Collections.emptyList());
	}

	@JsonIgnore
	public List<VehicleConfigurationEquipmentDto> getInitialOptions() {
		return Optional.ofNullable(this.getInitConfig()).isEmpty() ? Collections.emptyList()
				: Optional.ofNullable(this.getInitConfig().getVehicleConfigurationEquipments())
						.orElse(Collections.emptyList());
	}
}
