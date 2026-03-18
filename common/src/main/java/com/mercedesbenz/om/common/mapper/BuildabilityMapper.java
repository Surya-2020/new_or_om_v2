package com.mercedesbenz.om.common.mapper;

import static com.mercedesbenz.om.common.util.OmConstants.ZERO;

import com.mercedesbenz.om.common.dto.bbc.BuildabilityRequestDto;
import com.mercedesbenz.om.common.dto.bbc.ContractPartyDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.request.ApiV1BwfpsOrderRequest;
import com.mercedesbenz.om.common.dto.request.ApiV1OrderRequest;
import com.mercedesbenz.om.common.dto.request.rmh.ApiV1RmhOrderRequest;
import com.mercedesbenz.om.common.dto.response.ApiV1BwfpsOrderResponse;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import com.mercedesbenz.om.common.util.ConfigurationUtils;
import com.mercedesbenz.om.common.util.OmConstants;
import java.math.BigDecimal;
import java.util.Optional;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(uses = ZonedDateTimeMapper.class)
public interface BuildabilityMapper {

    BuildabilityMapper INSTANCE = Mappers.getMapper(BuildabilityMapper.class);

    BuildabilityRequestDto toBuildability(ApiV1OrderRequest source);

    ApiV1BwfpsOrderResponse fromRequest(ApiV1BwfpsOrderRequest request);

    default BuildabilityRequestDto toBuildability(ApiV1RmhOrderRequest source, MasterData masterData) {
        if (source == null) {
            return null;
        }

        BuildabilityRequestDto.BuildabilityRequestDtoBuilder buildabilityRequestDto = BuildabilityRequestDto.builder();

        var rmhData = source.getRmhData();
        var orderData = source.getOrderData();
        var configuration = masterData.getConfiguration();
        var additionalOptionsPrice = configuration.getOptions().stream()
                .filter(e -> Optional.ofNullable(e.getSelected())
                        .orElse(false))
                .mapToDouble(e -> e.getPriceInformation().getNetPrice())
                .sum();
        var options = configuration.getOptions().stream()
                .filter(e -> Optional.ofNullable(e.getSelected())
                        .orElse(false))
                .map(OrderOptionMapper.INSTANCE::fromCcsOption)
                .toList();

        if (orderData != null) {
            buildabilityRequestDto.portfolioId(orderData.getDataCatalogId());
            buildabilityRequestDto.vehicleContracts(VehicleContracts.builder()
                    .requestedDeliveryDateFrom(orderData.getRequestedCustomerDeliveryDateFrom())
                    .requestedDeliveryDateTo(orderData.getRequestedCustomerDeliveryDateTo())
                    .contractParty(ContractPartyDto.builder()
                            .contractPartyId(rmhData.getCustomerNumber())
                            .build())
                    .contractPrice(Optional.ofNullable(masterData.getFixedPrice())
                            .map(BigDecimal::doubleValue)
                            .orElse(ZERO))
                    .build());
        }
        buildabilityRequestDto.language(OmConstants.GERMAN_LANGUAGE);
        buildabilityRequestDto.vehicleConfiguration(VehicleConfiguration.builder()
                .vehicleConfigurationEquipments(options)
                .configurationId(ConfigurationUtils.buildConfigurationId(options))
                .build());
        buildabilityRequestDto.baseVehiclePrice(configuration.getBasePrice());
        buildabilityRequestDto.totalVehiclePrice(Double.sum(configuration.getBasePrice(), additionalOptionsPrice));

        return buildabilityRequestDto.build();
    }
}
