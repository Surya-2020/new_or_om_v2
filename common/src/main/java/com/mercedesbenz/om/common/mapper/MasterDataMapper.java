package com.mercedesbenz.om.common.mapper;

import static java.util.Collections.emptyList;
import static java.util.Objects.nonNull;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;

import com.mercedesbenz.om.common.dto.MasterDataDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.response.ApiV1MasterDataResponse;
import com.mercedesbenz.om.common.dto.response.ApiV1MasterDataResponse.PriceInformation;
import com.mercedesbenz.om.common.dto.response.ApiV1MasterDataResponse.Tax;
import com.mercedesbenz.om.common.dto.response.ApiV1MasterDataResponse.VehicleConfigurationEquipment;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import java.util.List;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {
    ZonedDateTimeMapper.class,
    BrandMapper.class,
    DeliveryLocationMapper.class,
    ConfigurationMapper.class,
    SessionMapper.class
}, builder = @Builder(disableBuilder = true))
public interface MasterDataMapper extends Mappable<MasterData, MasterDataDto> {

  MasterDataMapper INSTANCE = Mappers.getMapper(MasterDataMapper.class);

  @Mapping(target = "brand", source = "brand")
  @Mapping(target = "deliveryLocation", source = "deliveryLocation")
  @Mapping(target = "configuration", source = "configuration")
  @Mapping(target = "sessions", source = "sessions")
  MasterData toModel(MasterDataDto source);

  @Mapping(target = "brand", source = "brand")
  @Mapping(target = "deliveryLocation", source = "deliveryLocation")
  @Mapping(target = "configuration", source = "configuration")
  @Mapping(target = "sessions", source = "sessions")
  List<MasterData> toModel(List<MasterDataDto> sources);

  @Mapping(target = "brand", source = "brand")
  @Mapping(target = "deliveryLocation", source = "deliveryLocation")
  @Mapping(target = "configuration", source = "configuration")
  @Mapping(target = "sessions", source = "sessions")
  MasterDataDto toDto(MasterData source);

  @Mapping(target = "brand", source = "brand")
  @Mapping(target = "deliveryLocation", source = "deliveryLocation")
  @Mapping(target = "configuration", source = "configuration")
  @Mapping(target = "sessions", source = "sessions")
  List<MasterDataDto> toDto(List<MasterData> sources);

  @Mapping(target = "netPrice", source = "configuration.contractPrice")
  @Mapping(target = "customerNumber", source = "brand.customerNumber")
  @Mapping(target = "deliveryLocation", source = "deliveryLocation.tosKey")
  @Mapping(target = "consumingMarket", source = "targetCountry")
  @Mapping(target = "vehicleConfiguration.createdDate", source = "configuration.createdDate")
  @Mapping(target = "vehicleConfiguration.lastModifiedDate", source = "configuration.lastModifiedDate")
  @Mapping(target = "vehicleConfiguration.baumuster", source = "baumuster")
  @Mapping(target = "vehicleConfiguration.nationalSalesType", source = "nst")
  @Mapping(target = "vehicleConfiguration.vehicleBasePrice", source = "configuration.basePrice")
  @Mapping(target = "vehicleConfiguration.vehicleConfigurationEquipments", source = "configuration.options", qualifiedByName = "vehicleConfigurationEquipmentsMapper")
  @Mapping(target = "portfolioModelName", source = "customerModelName")
  ApiV1MasterDataResponse toResponse(MasterData source);

  @Named("vehicleConfigurationEquipmentsMapper")
  default List<VehicleConfigurationEquipment> vehicleConfigurationEquipmentsMapper(
      List<SelectableOptionCodeDto> options) {
    if (isEmpty(options)) {
      return emptyList();
    }

    return options.stream()
                  .map(this::toVehicleConfigurationEquipment)
                  .toList();
  }

  private VehicleConfigurationEquipment toVehicleConfigurationEquipment(
      SelectableOptionCodeDto option) {
    var builder = VehicleConfigurationEquipment.builder();

    builder.mandatory(option.getLocked() && option.getValid());
    builder.code(option.getCode());
    builder.codeType(option.getCodeType());
    builder.name(option.getName());

    var weight = option.getWeight();
    if (nonNull(weight)) {
      builder.bodyMountingWeightType(weight.getUnit());
      builder.bodyMountingWeight(weight.getAmount());
    }

    var priceInformation = option.getPriceInformation();
    if (nonNull(priceInformation)) {
      var taxes = priceInformation.getTaxes();

      builder.priceInformation(PriceInformation.builder()
                                               .price(priceInformation.getPrice())
                                               .netPrice(priceInformation.getNetPrice())
                                               .currency(priceInformation.getCurrency())
                                               .taxes(taxes.stream()
                                                           .map(tax ->
                                                               Tax.builder()
                                                                  .id(tax.getId())
                                                                  .amount(tax.getAmount())
                                                                  .baseAmount(tax.getBaseAmount())
                                                                  .charge(tax.getCharge())
                                                                  .rate(tax.getRate())
                                                                  .taxCode(tax.getTaxCode())
                                                                  .taxFlag(tax.getTaxFlag())
                                                                  .build())
                                                           .toList())
                                               .build());
    }

    builder.rebatable(option.getRebatable());
    builder.standard(option.getStandard());

    return builder.build();
  }
}
