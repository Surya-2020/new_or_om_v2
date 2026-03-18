package com.mercedesbenz.om.common.dto.ordertransmission;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderTransmission {
  private Boolean automatedTransmission;
  private String companyName;
  private Boolean isPortfolioModelName;
  private String poBox;
  private String street;
  private String postCode;
  private String city;
  private CountryInfo country;
  private CustomerInfo bbUse;
  private String quantityDiscountNumber;
  private CommercialInfo stockCode;
  private OrderIndicationDeliveryDate indicationOfDeliveryDate;
  private FinalDispatchInfo registrationCertControl;
  private String registrationCertRecipient;
}
