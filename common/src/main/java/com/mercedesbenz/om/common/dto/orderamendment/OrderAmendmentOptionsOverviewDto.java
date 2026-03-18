package com.mercedesbenz.om.common.dto.orderamendment;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderAmendmentOptionsOverviewDto {
	
	List<SelectableOptionCodeDto> standard;
	List<SelectableOptionCodeDto> options;

}
