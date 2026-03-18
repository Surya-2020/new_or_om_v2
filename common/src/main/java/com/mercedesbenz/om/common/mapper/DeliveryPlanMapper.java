package com.mercedesbenz.om.common.mapper;

import static com.mercedesbenz.om.common.util.PriceUtils.formatToGermanWithThousandsSeparator;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToGerman;

import com.mercedesbenz.om.common.dto.DeliveryPlanDto;
import com.mercedesbenz.om.common.dto.VehicleRequestDto;
import com.mercedesbenz.om.common.dto.response.ApiV1DeliveryPlanResponse;
import com.mercedesbenz.om.common.dto.response.ApiV1DeliveryPlanResponse.VolumeByModel;
import com.mercedesbenz.om.common.dto.response.ApiV1DeliveryPlanResponse.VolumeByMonth;
import com.mercedesbenz.om.common.dto.response.ApiV1DeliveryPlanVersionResponse;
import com.mercedesbenz.om.common.entity.DeliveryPlan;
import com.mercedesbenz.om.common.entity.json.VehicleRequest;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;

import java.math.BigDecimal;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface DeliveryPlanMapper extends Mappable<DeliveryPlan, DeliveryPlanDto> {

  DeliveryPlanMapper INSTANCE = Mappers.getMapper(DeliveryPlanMapper.class);

  @Mapping(target = "vehicleRequest", source = "vehicleRequest", qualifiedByName = "mapVehicleRequests")
  DeliveryPlanDto toDto(DeliveryPlan deliveryPlan);

  List<DeliveryPlanDto> toDto(List<DeliveryPlan> source);

  DeliveryPlan toModel(DeliveryPlanDto source);

  List<DeliveryPlan> toModel(List<DeliveryPlanDto> sources);

  @Mapping(target = "volumesByModel", source = "vehicleRequest", qualifiedByName = "volumeByModelMapper")
  ApiV1DeliveryPlanResponse toResponse(DeliveryPlan source);

  List<ApiV1DeliveryPlanResponse> toResponse(List<DeliveryPlan> source);

  @Mapping(target = "version", source = "id")
  ApiV1DeliveryPlanVersionResponse toResponse(Long id);

  VehicleRequestDto toDto(VehicleRequest vehicleRequest);
  
  @Named("mapVehicleRequests")
  default List<VehicleRequest> mapVehicleRequests(List<VehicleRequest> requests) {
      if (requests == null) {
          return null;
      }
      return requests.stream()
          .map(this::mapVehicleRequestWithFormattedPrice)
          .toList();
  }

  @Mapping(target = "netPriceFormatted", source = "netPrice", qualifiedByName = "formatNetPrice")
  VehicleRequest mapVehicleRequestWithFormattedPrice(VehicleRequest vehicleRequest);

  @Named("formatNetPrice")
  default String formatNetPrice(BigDecimal netPrice) {
      if (netPrice == null) {
          return null;
      }
      return formatToGerman(netPrice.doubleValue());
  }
  
  @Named("volumeByModelMapper")
  default List<VolumeByModel> volumeByModelMapper(List<VehicleRequest> vehicleRequest) {
    return vehicleRequest.stream()
                         .map(request -> VolumeByModel.builder()
                                                      .baumuster(request.getBaumuster())
                                                      .nationalSalesType(request.getNst())
                                                      .colorCode(request.getColor())
                                                      .basePrice(
                                                          formatToGermanWithThousandsSeparator(
                                                              request.getNetPrice()
                                                                     .doubleValue(),
                                                              "€"))
                                                      .plannedVolume(0)
                                                      .volumesByMonth(
                                                          request.getMonthlyPlannedVolumes()
                                                                 .stream()
                                                                 .map(mpv -> VolumeByMonth.builder()
                                                                                          .month(
                                                                                              mpv.getMonth()
                                                                                                 .getDisplayName(
                                                                                                     TextStyle.SHORT,
                                                                                                     Locale.ENGLISH))
                                                                                          .volumesPlanned(
                                                                                              mpv.getVolume())
                                                                                          .orderNumberFrom(
                                                                                              0)
                                                                                          .orderNumberTo(
                                                                                              0)
                                                                                          .build())
                                                                 .toList())
                                                      .build())
                         .toList();
  }
}
