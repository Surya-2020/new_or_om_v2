package com.mercedesbenz.om.common.dto.ordertransmission;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderInfoMetadata {
  private List<CountryInfo> countryOptions;
  private List<CommercialInfo> stockCodeOptions;
  private List<CustomerInfo> bbUseOptions;
  private List<FinalDispatchInfo> registrationCertControlOptions;
  private List<OrderIndicationDeliveryDate> indicationOfDeliveryDateOptions;
}
