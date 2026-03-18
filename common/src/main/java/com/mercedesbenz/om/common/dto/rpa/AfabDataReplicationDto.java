package com.mercedesbenz.om.common.dto.rpa;

import static com.mercedesbenz.om.common.util.OmConstants.RPA_NAME;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.util.OmConstants;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AfabDataReplicationDto implements RpaResult {

  private String vehicleIdentNr;
  private String produktionswerkName;
  private String produktionswerkNummer;
  private String deltagewicht;
  private String einsatzland;
  private List<String> colorCode;
  private List<String> codes;
  private String fertigstellungstterminErr;
  private String anderbarkeitsdatum;
  private String erstesRechnungsdatum;
  private String produktionsNummer;
  private String fertigIst; // vehicle production end date = productionCompletedDate
  private String versandAbWerk; // vehicle dispatched date
  private String gltBatErr;
  private String ubernahmedatum;
  private String datumBankStatusFinal;
  private String orderValueExcVat = OmConstants.DEFAULT_PRICE;
  private String transportversicherung;
  private String uberfhhrungskostenAbh;
  private String kfzBriedNr;
  private String briefversandDate;
  private String ltQuote;
  private String hinweis;
  private String aufbauherstellerName;
  private String aufbauherstellerNummer;
  private String regiekosten = OmConstants.DEFAULT_PRICE;
  private String preisAufbauten = OmConstants.DEFAULT_PRICE;
  private String transportOrt;
  private String ort;

  @Override
  public void update(Order order) {
    order.setLastModifiedBy(RPA_NAME);
    order.setReplicationTimestamp(Instant.now());
  }
}
