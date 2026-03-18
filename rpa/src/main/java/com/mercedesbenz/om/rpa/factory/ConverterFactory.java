package com.mercedesbenz.om.rpa.factory;

import static com.mercedesbenz.om.common.util.OmConstants.BLANK;

import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.dto.rpa.AfabOrderInput;
import com.mercedesbenz.om.common.dto.rpa.ZwangsVerbindungCreationDto;
import com.mercedesbenz.om.rpa.converter.Converter;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class ConverterFactory {

  private static final DateTimeFormatter ABH_DATE_TIME_FORMATTER =
      DateTimeFormatter.ofPattern("ddMMyyyy");
  private static final String DASH = "_";

  private ConverterFactory() {
  }

  public static Function<AbhOrderCreationDto, Map<String, Object>>
  getAbhOrderCreationConverter(Integer index) {
    return input -> {
      Map<String, Object> abhOrderCreationInput = new HashMap<>();
      abhOrderCreationInput.put("discountable" + DASH + index, "N");
      abhOrderCreationInput.put("deltaWeight" + DASH + index, "0");
      abhOrderCreationInput.put("anzahlFahrzeuge" + DASH + index, "1");
      abhOrderCreationInput.put(
          "warranty" + DASH + index, Objects.equals(1, input.getWarranty()) ? "N" : BLANK);
      abhOrderCreationInput.put(
          "vehicleBodyTypeKeyWithZeros" + DASH + index, input.getVehicleBodyTypeKey()
                                                             .concat("00"));
      abhOrderCreationInput.put("vehicleBodyTypeName" + DASH + index,
          input.getVehicleBodyTypeName());
      abhOrderCreationInput.put("releaseDate" + DASH + index, formatDate(input.getReleaseDate()));
      abhOrderCreationInput.put("releaseNumber" + DASH + index, input.getReleaseNumber());
      abhOrderCreationInput.put("abhNumber" + DASH + index, input.getAbhNumber());
      abhOrderCreationInput.put("abhName" + DASH + index, input.getAbhName());
      abhOrderCreationInput.put("processId" + DASH + index, input.getProcessId());
      abhOrderCreationInput.put("offerDate" + DASH + index, formatDate(input.getOfferDate()));
      abhOrderCreationInput.put("validityTime" + DASH + index, formatDate(input.getValidityTime()));
      abhOrderCreationInput.put("moddingCenterOfGravity" + DASH + index,
          input.getModdingCenterOfGravity());
      abhOrderCreationInput.put(
          "primeContractorShipType" + DASH + index, input.getPrimeContractorShipType());
      abhOrderCreationInput.put("partnerStatus" + DASH + index, input.getPartnerStatus());
      abhOrderCreationInput.put("moddingTime" + DASH + index, input.getModdingTime());
      return abhOrderCreationInput;
    };
  }

  public static Function<ZwangsVerbindungCreationDto, Map<String, Object>>
  getZwangsVerbindungCreationConverter(Integer index) {
    return input -> {
      Map<String, Object> zwangsVerbindungCreationInput = new HashMap<>();
      zwangsVerbindungCreationInput.put("preisAufbauten" + DASH + index, input.getPreisAufbauten());
      zwangsVerbindungCreationInput.put("regieKosten" + DASH + index, input.getRegieKosten());
      return zwangsVerbindungCreationInput;
    };
  }

  public static <T extends AfabOrderInput> Function<T, Map<String, Object>> getConverter() {
    return Converter::convert;
  }

  private static String formatDate(ZonedDateTime input) {
    return ABH_DATE_TIME_FORMATTER.format(input);
  }

  private static String formatDate(LocalDate input) {
    return ABH_DATE_TIME_FORMATTER.format(input);
  }
}
