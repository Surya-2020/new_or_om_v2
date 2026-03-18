package com.mercedesbenz.om.common.enumeration;

import com.mercedesbenz.om.common.entity.TechData;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TechDataAttributes {
  MCODECS("Verkaufscode (O)", TechData::getMcodecs, null),
  MODLINE("Modell", TechData::getModline, TechData::setModline),
  MOTEXT1("Modellbezeichnung", TechData::getMotext1, TechData::setMotext1),
  ZZLIEFZEIT("Lieferzeit Grundfahrzeug IN KW", TechData::getZzliefezeit, TechData::setZzliefezeit),
  PURCPRICE("UPE Netto", TechData::getPurcprice, TechData::setPurcprice),
  ZZNRBBETRAG("NO-RETURN Bonus EUR", TechData::getZznrbbetrag, TechData::setZznrbbetrag),
  ZZNRBPROZ("NO-RETURN Bonus %", TechData::getZznrbproz, TechData::setZznrbproz),
  ZZLF("Leasingfaktor Grundfahrzeug", TechData::getZzlf, TechData::setZzlf),
  ZZRADIO("Radio Flag", TechData::getZzradio, TechData::setZzradio),
  ZZRFILTER("Rußpartikelfilter", TechData::getZzrfilter, TechData::setZzrfilter),
  ZZMOTOR("Motor (Kw)", TechData::getZzmotor, TechData::setZzmotor),
  CUBIC_CAPACITY("Hubraum  (ccm)", TechData::getCubicCapacity, TechData::setCubicCapacity),
  ZZZULGEWICHT("Zulässiges Gesamtgewicht", TechData::getZzzulgewicht, TechData::setZzzulgewicht),
  ZZREIFEN_V("Reifen, vorne", TechData::getZzreifenV, TechData::setZzreifenV),
  ZZREIFEN_H("Reifen, hinten", TechData::getZzreifenH, TechData::setZzreifenH),
  ZZSTARTSTO("Start-STOP-Anlage", TechData::getZzstartsto, TechData::setZzstartsto),
  ZZKENNZZEILTYP("TODO", TechData::getZzkennzzeyltyp, TechData::setZzkennzzeyltyp),
  ZZEMISSWERT2("CO2 Kohlendioxid Maßeinheit:  g/Km-H", TechData::getZzemisswert2,
      TechData::setZzemisswert2),
  ZZPM("Partikelmasse Maßeinheit:  g/Km-H", TechData::getZzpm, TechData::setZzpm),
  ZZNOX("Nox Stickstoffoxide Maßeinheit:  g/Km-H", TechData::getZznox, TechData::setZznox),
  ZZHC("HC Kohlenwasserstoff Maßeinheit:  g/Km-H", TechData::getZzhc, TechData::setZzhc),
  ZZNOCHC("NOxHC Summe NOx und HC Maßeinheit:  g/Km-H", TechData::getZznochc, TechData::setZznochc),
  ZZCO("CO  Kohlenmonoxid Maßeinheit:  g/Km-H", TechData::getZzco, TechData::setZzco),
  ZZNMHC("Nichtmethan-Kohlenwasserstoff Maßeinheit:  g/Km-H", TechData::getZznmhc,
      TechData::setZznmhc),
  ZZSCHKL("Schadstoffklasse", TechData::getZzschkl, TechData::setZzschkl),
  ZZVERBRAUCH("Kraftstoffverbrauch im Durchschnitt pro 100/Km oder pro Betriebsstunde",
      TechData::getZzverbrauch, TechData::setZzverbrauch),
  ZZTREIBSTOFF_U("Liter Treibstoffeinheit fossil", TechData::getZztreibstoffU,
      TechData::setZztreibstoffU),
  ZZVERBRAUCH2("Stromverbauch IN KWh pro 100Km/ pro h", TechData::getZzverbrauch2,
      TechData::setZzverbrauch2),
  ZZTREIBSTOFF2_U("Kw  Treibstoffeinheit elektrisch", TechData::getZztreibstoff2U,
      TechData::setZztreibstoff2U),
  ZZREICHWEITE2("Reichweite rein elektrisch", TechData::getZzreichweite2,
      TechData::setZzreichweite2),
  ZZKBA_HST("Herstellerschlüsselnummer", TechData::getZzkbaHst, TechData::setZzkbaHst),
  ZZKBA_MOD("Typenschlüsselnummer", TechData::getZzkbaMod, TechData::setZzkbaMod),
  ZZKBA_ESN("Emissionschlüsselnummer", TechData::getZzkbaEsn, TechData::setZzkbaEsn),
  ZZKBA_SEG("KBA Segment", TechData::getZzkbaSeg, TechData::setZzkbaSeg),
  ZZKBA_MREIHE("KBA Modellreihe", TechData::getZzkbaMreihe, TechData::setZzkbaMreihe),
  ZZBAUREIHE("Baureihe", TechData::getZzbaureihe, TechData::setZzbaureihe),
  ZZAUSSTATT("Ausstattungslinie", TechData::getZzausstatt, TechData::setZzausstatt),
  ZZREIFENMENGE_V("Reifenmenge vorne", TechData::getZzreifenmengeV, TechData::setZzreifenmengeV),
  ZZREIFENMENGE_H("Reifenmenge hinten", TechData::getZzreifenmengeH, TechData::setZzreifenmengeH);

  private final String description;
  private final Function<TechData, String> getter;
  private final BiConsumer<TechData, String> setter;

  public static String getAttributeValue(TechData techData, TechDataAttributes attribute) {
    return Objects.nonNull(attribute.getter) ? attribute.getter.apply(techData) : null;
  }

  public static void setTechDataField(TechData techData, TechDataAttributes attribute,
      String value) {
    if (Objects.nonNull(attribute.setter)) {
      attribute.setter.accept(techData, value);
    }
  }
}
