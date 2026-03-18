package com.mercedesbenz.om.common.export.model;

import static com.mercedesbenz.om.common.util.OmConstants.ABH_LEGACY_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static com.mercedesbenz.om.common.util.OmConstants.FAKTOR;
import static com.mercedesbenz.om.common.util.OmConstants.HILFSCODE_LEGACY_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.LAUFLEIST;
import static com.mercedesbenz.om.common.util.OmConstants.LAUFZEIT;
import static com.mercedesbenz.om.common.util.OmConstants.LEASFAKTOR;
import static com.mercedesbenz.om.common.util.OmConstants.LEGACY_CODE_NINE;
import static com.mercedesbenz.om.common.util.OmConstants.RATE;
import static com.mercedesbenz.om.common.util.OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.SPACE;
import static com.mercedesbenz.om.common.util.OmConstants.VPREI;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO_CODE_TYPE;
import static com.mercedesbenz.om.common.util.PriceUtils.formatToGerman;
import static java.lang.Double.sum;
import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.StringUtils.isEmpty;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;
import com.mercedesbenz.om.common.util.XmlExtractorUtils;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class LeasingFaktorIntOrderCsvContentHolder extends BaseContentHolder {

  private String status;
  private String externalReferenceNumber;
  private String belnr;
  private String commissionNumber;
  private String requestedDeliveryDateFrom;
  private String ruckrustungRuckfuhrung;
  private String ibisNumber;
  private String createdDate;
  private String werksabgabepreis;
  private String rabattfahigListenpreis;
  private String kaufpreis;
  private String uberfuhrungskosten;
  private String kontrolleSumme;
  private String lf2NichtNachlassfahigerUmfang;
  private String bestelljahr;
  private String typ;
  private String laufleistung;
  private String llGesamt;
  private String laufzeitMonate;
  private String rate;
  private String nettopreis;
  private String leasfaktor;
  private String faktor;

  public static LeasingFaktorIntOrderCsvContentHolder fromOrder(Order source,
      Optional<MasterData> portfolio) {
    var request = source.getRequest();
    var vehicleConfiguration = source.getVehicleConfiguration();
    var vehicleConfigurationEquipments = vehicleConfiguration.getVehicleConfigurationEquipments();

    var laufleist = XmlExtractorUtils.extractValueFromXml(request, LAUFLEIST);
    var laufzeit = XmlExtractorUtils.extractValueFromXml(request, LAUFZEIT);
    var rate = XmlExtractorUtils.extractValueFromXml(request, RATE);
    var vprei = XmlExtractorUtils.extractValueFromXml(request, VPREI);
    var leasfaktor = XmlExtractorUtils.extractValueFromXml(request, LEASFAKTOR);
    var faktor = XmlExtractorUtils.extractValueFromXml(request, FAKTOR);

    double netVehiclePrice = Optional.ofNullable(source.getBaseVehiclePrice())
                                     .map(BigDecimal::doubleValue)
                                     .orElse(0.0D);

    var ruckrustungRuckfuhrung = Optional.of(formatToGerman(vehicleConfigurationEquipments
                                             .stream()
                                             .filter(e -> nonNull(e.getLegacyCodeType()))
                                             .filter(e -> RUCKRUSTUNG_LEGACY_CODE_TYPE.equals(e.getLegacyCodeType()))
                                             .map(VehicleConfigurationEquipmentDto::getPriceInformation)
                                             .mapToDouble(PriceInformationDto::getNetPrice)
                                             .sum()))
                                         .orElse(BLANK);

    var werksabgabepreis = formatToGerman(
        sum(netVehiclePrice, vehicleConfigurationEquipments
            .stream()
            .filter(e ->
                isEmpty(e.getLegacyCodeType()) ||
                Set.of(ABH_LEGACY_CODE_TYPE,
                       HILFSCODE_LEGACY_CODE_TYPE)
                   .contains(e.getLegacyCodeType())
            )
            .map(VehicleConfigurationEquipmentDto::getPriceInformation)
            .filter(pi -> nonNull(pi.getNetPrice()))
            .mapToDouble(PriceInformationDto::getNetPrice)
            .sum()));

    var rabattfahigListenpreis = formatToGerman(
        sum(netVehiclePrice, vehicleConfigurationEquipments
            .stream()
            .filter(e -> Optional.ofNullable(e.getRebatable())
                                 .orElse(false))
            .map(VehicleConfigurationEquipmentDto::getPriceInformation)
            .filter(pi -> nonNull(pi.getNetPrice()))
            .mapToDouble(PriceInformationDto::getNetPrice)
            .sum()));

    var kaufpreis = formatToGerman(sum(
        netVehiclePrice * (1 - portfolio
                                   .map(MasterData::getDiscountBaseVehicle)
                                   .orElse(0.0d) / 100),
        vehicleConfigurationEquipments
            .stream()
            .filter(e -> nonNull(e.getRebatable()))
            .filter(e ->
                isEmpty(e.getLegacyCodeType()) ||
                Set.of(ZERO_CODE_TYPE,
                       ABH_LEGACY_CODE_TYPE,
                       HILFSCODE_LEGACY_CODE_TYPE)
                   .contains(e.getLegacyCodeType()))
            .filter(e -> nonNull(e.getPriceInformation()) &&
                         nonNull(e.getPriceInformation()
                                  .getNetPrice()))
            .mapToDouble(e -> {
              if (e.getRebatable()) {
                return e.getPriceInformation()
                        .getNetPrice() * (1 -
                                          portfolio
                                              .map(MasterData::getDiscountEquipment)
                                              .orElse(0.0d) / 100);
              }
              return e.getPriceInformation()
                      .getNetPrice();
            })
            .sum()));

    var uberfuhrungskosten = formatToGerman(vehicleConfigurationEquipments
        .stream()
        .filter(e -> LEGACY_CODE_NINE.equals(e.getLegacyCodeType()))
        .map(VehicleConfigurationEquipmentDto::getPriceInformation)
        .filter(pi -> nonNull(pi.getNetPrice()))
        .mapToDouble(PriceInformationDto::getNetPrice)
        .sum());

    var kontrolleSumme = formatToGerman(
        sum(netVehiclePrice, vehicleConfigurationEquipments
            .stream()
            .map(VehicleConfigurationEquipmentDto::getPriceInformation)
            .filter(pi -> nonNull(pi.getNetPrice()))
            .mapToDouble(PriceInformationDto::getNetPrice)
            .sum()));

    var lf2NichtNachlassfahigerUmfang = formatToGerman(vehicleConfigurationEquipments
        .stream()
        .filter(e -> nonNull(e.getLegacyCodeType()))
        .filter(e ->
            Set.of(HILFSCODE_LEGACY_CODE_TYPE, ABH_LEGACY_CODE_TYPE)
               .contains(e.getLegacyCodeType()))
        .map(VehicleConfigurationEquipmentDto::getPriceInformation)
        .filter(pi -> nonNull(pi.getNetPrice()))
        .mapToDouble(PriceInformationDto::getNetPrice)
        .sum());

    return LeasingFaktorIntOrderCsvContentHolder.builder()
                                                .status(source.getStatus()
                                                              .getColor()
                                                              .name() +
                                                        SPACE +
                                                        source.getStatus()
                                                              .getDescription())
                                                .externalReferenceNumber(Optional.ofNullable(
                                                                                     source.getExternalReferenceNumber())
                                                                                 .orElse(BLANK))
                                                .belnr(Optional.ofNullable(
                                                                   source.getBelnr())
                                                               .map(String::valueOf)
                                                               .orElse(BLANK))
                                                .commissionNumber(Optional.ofNullable(
                                                                              source.getNumber())
                                                                          .orElse(BLANK))
                                                .requestedDeliveryDateFrom(
                                                    Optional.ofNullable(
                                                                source.getRequestedDeliveryDateFrom())
                                                            .map(DD_MM_YYYY_DTF::format)
                                                            .orElse(BLANK))
                                                .ruckrustungRuckfuhrung(ruckrustungRuckfuhrung)
                                                .ibisNumber(
                                                    Optional.ofNullable(source.getIbisNumber())
                                                            .orElse(BLANK))
                                                .createdDate(
                                                    Optional.of(source.getCreatedDate())
                                                            .map(DD_MM_YYYY_DTF::format)
                                                            .orElse(BLANK))
                                                .werksabgabepreis(werksabgabepreis)
                                                .rabattfahigListenpreis(rabattfahigListenpreis)
                                                .kaufpreis(kaufpreis)
                                                .uberfuhrungskosten(uberfuhrungskosten)
                                                .kontrolleSumme(kontrolleSumme)
                                                .lf2NichtNachlassfahigerUmfang(
                                                    lf2NichtNachlassfahigerUmfang)
                                                .bestelljahr(Optional.of(source.getCreatedDate())
                                                                     .map(ZonedDateTime::getYear)
                                                                     .map(String::valueOf)
                                                                     .orElse(BLANK))
                                                .typ(portfolio
                                                    .map(MasterData::getSalesReferenceName)
                                                    .map(e -> e.replaceAll("\\r\\n|\\r|\\n|\\t",
                                                        StringUtils.EMPTY))
                                                    .orElse(BLANK))
                                                .laufleistung(laufleist)
                                                .llGesamt(BLANK)
                                                .laufzeitMonate(laufzeit)
                                                .rate(rate)
                                                .nettopreis(formatToGerman(vprei))
                                                .leasfaktor(leasfaktor)
                                                .faktor(faktor)
                                                .build();
  }

  @Override
  public Object[] getContent() {
    return new Object[]{
        status,
        externalReferenceNumber,
        belnr,
        commissionNumber,
        requestedDeliveryDateFrom,
        ruckrustungRuckfuhrung,
        ibisNumber,
        createdDate,
        werksabgabepreis,
        rabattfahigListenpreis,
        kaufpreis,
        uberfuhrungskosten,
        kontrolleSumme,
        lf2NichtNachlassfahigerUmfang,
        bestelljahr,
        typ,
        laufleistung,
        llGesamt,
        laufzeitMonate,
        rate,
        nettopreis,
        leasfaktor,
        faktor
    };
  }
}
