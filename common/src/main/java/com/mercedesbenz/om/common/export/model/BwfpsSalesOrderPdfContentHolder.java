package com.mercedesbenz.om.common.export.model;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Contact;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class BwfpsSalesOrderPdfContentHolder extends BaseContentHolder {

  private String mercedesImage;
  private Order order;
  private String orderDate;
  private MasterData masterData;
  private List<VehicleConfigurationEquipmentDto> lackierung;
  private List<VehicleConfigurationEquipmentDto> fahrzeugausstattung;
  private List<VehicleConfigurationEquipmentDto> weitereSachverhalte;
  private String ausstattung;
  private String ruckfuhrungskosten;
  private List<VehicleConfigurationEquipmentDto> ruckrustung;
  private Contact salesContactMbag;
  private Map<String, String> clientContact;
  private String gesamtPreisBrutto;
  private String gesamtPreisNetto;
  private String gesamtPreisInklUSt;
  private String rebatablePrices;
  private String abschlag;
  private String uberfuhrungskosten;
  private String basePrice;

  @Override
  public Object[] getContent() {
    return new Object[]{
        mercedesImage,
        order,
        orderDate,
        masterData,
        lackierung,
        fahrzeugausstattung,
        weitereSachverhalte,
        ausstattung,
        ruckfuhrungskosten,
        ruckrustung,
        salesContactMbag,
        clientContact,
        gesamtPreisBrutto,
        gesamtPreisNetto,
        gesamtPreisInklUSt,
        rebatablePrices,
        abschlag,
        uberfuhrungskosten,
        basePrice
    };
  }
}

