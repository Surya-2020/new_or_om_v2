package com.mercedesbenz.om.common.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.util.OmConstants;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderRequestDto {
	private String portfolioId;
	private String externalReferenceNumber;
	private DeliveryLocation deliveryLocation;
	private BigDecimal baseVehiclePrice;
	private Double totalVehiclePrice;
	private Double deltaWeight;
	private VehicleContracts vehicleContracts;
	private VehicleConfiguration vehicleConfiguration;

	public static CreateOrderRequestDto formOrderRequest(Order source) {

		List<VehicleConfigurationEquipments> mappedConfigurations = source.getVehicleConfiguration()
				.getVehicleConfigurationEquipments().stream()
				.map(vehicleConfig -> new VehicleConfigurationEquipments(vehicleConfig.getCode(),
						vehicleConfig.getCodeType(),
						new PriceInformationRequestDto(vehicleConfig.getPriceInformation().getNetPrice())))
				.collect(Collectors.toList());
		return  CreateOrderRequestDto.builder().portfolioId(source.getPortfolioId().toString())
													.externalReferenceNumber(source.getExternalReferenceNumber())
													.baseVehiclePrice(source.getBaseVehiclePrice())
													.totalVehiclePrice(source.getTotalVehiclePrice())
													.deltaWeight(source.getDeltaWeight())
													.deliveryLocation(
															DeliveryLocation.builder()
															.tosKey(source.getDeliveryLocation().getTosKey())
															.build())
													.vehicleContracts(VehicleContracts.builder()
															.requestedDeliveryDateFrom(LocalDate.now())
															.requestedDeliveryDateTo(LocalDate.now())
															.contractParty(ContractParty.builder()
																	.contractPartyId(source.getVehicleContracts().getContractParty().getContractPartyId())
																	.build())
															.contractPrice(source.getVehicleContracts().getContractPrice()).build())
													.vehicleConfiguration(VehicleConfiguration.builder().baumuster(source.getBaumuster())
															.nationalSalesType(source.getNst()).vehicleConfigurationEquipments(mappedConfigurations)
															.build())
													.build();
	}
}

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Builder
class DeliveryLocation {

	private String tosKey;

}

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
class VehicleContracts {
	@NotNull
	@JsonFormat(pattern = OmConstants.YYYY_MM_DD)
	private LocalDate requestedDeliveryDateFrom;
	@NotNull
	@JsonFormat(pattern = OmConstants.YYYY_MM_DD)
	private LocalDate requestedDeliveryDateTo;
	@NotNull
	@Valid
	private ContractParty contractParty;
	@NotNull
	private Double contractPrice;
}

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
class VehicleConfiguration {
	private String baumuster;
	private String nationalSalesType;
	private List<VehicleConfigurationEquipments> vehicleConfigurationEquipments;
}

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
class VehicleConfigurationEquipments {

	private String code;
	private String codeType;
	private PriceInformationRequestDto priceInformation;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
class PriceInformationRequestDto {
	private Double netPrice;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
class ContractParty {
	private String contractPartyId;
}

