package com.mercedesbenz.om.common.dto.bulkorder;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkOrderDto {

	private List<BulkOrderDetailsDto> bulkOrderDetailsDto;
	private Boolean isBuildable;
	 private List<Long> orderIds;
	 
}
