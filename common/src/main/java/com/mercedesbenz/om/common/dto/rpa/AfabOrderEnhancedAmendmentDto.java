package com.mercedesbenz.om.common.dto.rpa;


import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.exception.DataValidationException;
import com.mercedesbenz.om.common.util.OmConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@Data
@Builder
public class AfabOrderEnhancedAmendmentDto implements AfabOrderAmendment {

  private String stockVehicleNumber;
  private String commissionNumber;
  private String annullierungsgrund;
  private String customerNumber;
  private String orderCreationDate;
  private String requestedDeliveryDateFrom;
  private String customerLegalName;
  private String externalOrderId;
  private String fremdverwendung;
  private String baumuster;
  private String targetCountry;
  private String deltaWeight;
  private List<String> optionCodes;
  private List<String> customerOptionCodes;
  private String colorCode;
  private String tosKey;
  private String incoterm;
  private String ort;
  private String quantityDiscountNumber;

  public AfabOrderEnhancedAmendmentDto setConstantValues() {
    this.annullierungsgrund = OmConstants.ONE;
    this.fremdverwendung = OmConstants.F;
    this.incoterm = OmConstants.DAP;
    return this;
  }


  public void validate(List<VehicleConfigurationEquipmentDto> options) {
    var mandatoryFields = new ArrayList<String>();

    if (StringUtils.isBlank(this.getCommissionNumber())) {
      mandatoryFields.add(OmConstants.COMMISSION_NUMBER);
    }
    if (StringUtils.isBlank(this.getStockVehicleNumber())) {
      mandatoryFields.add(OmConstants.STOCK_VEHICLE_NUMBER);
    }
    if (StringUtils.isBlank(this.getCustomerNumber())) {
      mandatoryFields.add(OmConstants.CUSTOMER_NUMBER);
    }
    if (StringUtils.isBlank(this.getCustomerLegalName())) {
      mandatoryFields.add(OmConstants.CUSTOMER_LEGAL_NAME);
    }
    if (StringUtils.isBlank(this.getOrt())) {
      mandatoryFields.add(OmConstants.ORT);
    }
    if (StringUtils.isBlank(this.getQuantityDiscountNumber())) {
      mandatoryFields.add(OmConstants.QUANTITY_DISCOUNT_NUMBER);
    }
    if (StringUtils.isBlank(this.getRequestedDeliveryDateFrom())) {
      mandatoryFields.add(OmConstants.REQUESTED_DELIVERY_DATE_FROM);
    }
    if (StringUtils.isBlank(this.getBaumuster())) {
      mandatoryFields.add(OmConstants.BAUMUSTER);
    }
    if (StringUtils.isBlank(this.getTargetCountry())) {
      mandatoryFields.add(OmConstants.TARGET_COUNTRY);
    }
    if (StringUtils.isBlank(this.getDeltaWeight())) {
      mandatoryFields.add(OmConstants.DELTA_WEIGHT);
    }
    if (StringUtils.isBlank(this.getTosKey())) {
      mandatoryFields.add(OmConstants.TOS_KEY);
    }
    if (Objects.isNull(this.getOptionCodes())) {
      mandatoryFields.add(OmConstants.OPTION_CODES);
    }
    if (StringUtils.isBlank(this.getColorCode()) || options.stream()
                                                           .filter(e -> e.getCodeType()
                                                                         .equals(COLOUR_CODE_TYPE))
                                                           .toList()
                                                           .size() != 1) {
      mandatoryFields.add(OmConstants.COLOR_CODE);
    }

    if (!mandatoryFields.isEmpty()) {
      throw new DataValidationException(String.join(OmConstants.COMMA,
          mandatoryFields));
    }
  }

  @Override
  public void validate(Consumer<AfabOrderAmendment> validation) {
    validation.accept(this);
  }

  @Override
  public Map<String, Object> convert(Function<AfabOrderAmendment, Map<String, Object>> converter) {
    return converter.apply(this);
  }
}
