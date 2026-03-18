package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderMatchingDto {

	private Long brandId;
	private OrderMatching orderMatching;

}
