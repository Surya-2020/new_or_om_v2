package com.mercedesbenz.om.common.dto.ordertransmission;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderMatching {
	
  private Boolean automatedOrderMatching;
  private String deliveryDateAccuracy;
  private String deliveryDateAdjust;
  private Boolean orderShift;
  private List<MatchingCriteria> matchingCriteria;
  
}
