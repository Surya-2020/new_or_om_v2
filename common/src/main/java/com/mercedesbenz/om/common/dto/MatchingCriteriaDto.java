package com.mercedesbenz.om.common.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.ordertransmission.MatchingCriteria;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MatchingCriteriaDto {
	private Long brandId;
	private List<MatchingCriteria> matchingCriteria;
	private List<MatchingCriteria> previousMatchingCriteria;

}
