package com.mercedesbenz.om.common.dto.orderamendment;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConfigurationChangesDto {

	private OrderAmendmentPortfolioDto portfolio;
	private OrderAmendmentOptionsOverviewDto addedComponents;
	private OrderAmendmentOptionsOverviewDto removedComponents;
}
