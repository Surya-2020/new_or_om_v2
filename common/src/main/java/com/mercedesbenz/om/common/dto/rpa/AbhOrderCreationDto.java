package com.mercedesbenz.om.common.dto.rpa;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AbhOrderCreationDto {

  private String vehicleBodyTypeKey;
  private String vehicleBodyTypeName;
  private ZonedDateTime releaseDate;
  private String releaseNumber;
  private String abhNumber;
  private String abhName;
  private String processId;
  private ZonedDateTime offerDate;
  private LocalDate validityTime;
  private Integer moddingCenterOfGravity;
  private String primeContractorShipType;
  private String partnerStatus;
  private Integer moddingTime;
  private Integer warranty;
  private String subject;
  private String abhId;

  public Map<String, Object> convert(Function<AbhOrderCreationDto, Map<String, Object>> converter) {
    return converter.apply(this);
  }

  public void validate(Consumer<AbhOrderCreationDto> validation) {
    validation.accept(this);
  }
}
