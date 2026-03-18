package com.mercedesbenz.om.common.dto.rpa;

import static org.apache.commons.lang3.StringUtils.isEmpty;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ZwangsVerbindungCreationDto {

  private String offerDetails;
  private String preisAufbauten;
  private String regieKosten;
  private String purchaseNumber;

  public boolean isOfferDetailsValid() {
    return isEmpty(offerDetails) || offerDetails.length() < 101;
  }

  public Map<String, Object> convert(
      Function<ZwangsVerbindungCreationDto, Map<String, Object>> converter) {
    return converter.apply(this);
  }

  public void validate(Consumer<ZwangsVerbindungCreationDto> validation) {
    validation.accept(this);
  }
}
