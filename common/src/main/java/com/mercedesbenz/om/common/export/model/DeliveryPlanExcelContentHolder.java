package com.mercedesbenz.om.common.export.model;

import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static java.time.format.TextStyle.SHORT;
import static java.util.Comparator.comparingInt;
import static java.util.Locale.ENGLISH;
import static java.util.Optional.ofNullable;

import java.math.BigDecimal;
import java.util.List;

import com.mercedesbenz.om.common.entity.DeliveryPlan;
import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;
import com.mercedesbenz.om.common.util.PriceUtils;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryPlanExcelContentHolder extends BaseContentHolder {

  private String month;
  private String vehicleClass;
  private String vehicleBody;
  private String baumuster;
  private String nstMbOr;
  private String customerModelName;
  private Integer holdingPeriod;
  private Double netPrice;
  private String color;
  private Integer monthlyPlannedVolumes;
  private Long monthlyPDI;

  public static List<DeliveryPlanExcelContentHolder> fromDeliveryPlan(DeliveryPlan source) {
    var brand = source.getBrand();
    var isUK = brand.isUK();

    return source.getVehicleRequest()
                 .stream()
                 .flatMap(request ->
                     request.getMonthlyPlannedVolumes()
                            .stream()
                            .sorted(comparingInt(mpv -> mpv.getMonth()
                                                           .getValue()))
                            .map(mpv -> builder()
                                .month(mpv.getMonth()
                                          .getDisplayName(SHORT, ENGLISH))
                                .monthlyPlannedVolumes(mpv.getVolume())
                                .monthlyPDI(mpv.getPdi())
                                .vehicleClass(request.getVehicleClass())
                                .vehicleBody(request.getVehicleBody())
                                .baumuster(request.getBaumuster())
                                .nstMbOr(request.getNst())
                                .customerModelName(format(request.getCustomerModelName()))
                                .holdingPeriod(request.getHoldingPeriod())
                                .netPrice(ofNullable(request.getNetPrice())
                                	.map(BigDecimal::doubleValue)	
                                	.map(PriceUtils::roundToHundredths)	
                                    .orElse(
                                        ZERO))
                                .color(request.getColor())
                                .build()
                            )
                 )
                 .toList();
  }

  private static String format(String source) {
    return ofNullable(source)
        .map(text -> text.replaceAll("\\R", ""))
        .orElse(BLANK);
  }

  @Override
  public Object[] getContent() {
    return new Object[]{
        month,
        vehicleClass,
        vehicleBody,
        baumuster,
        nstMbOr,
        customerModelName,
        holdingPeriod,
        netPrice,
        color,
        monthlyPlannedVolumes,
        monthlyPDI,
    };
  }
}
