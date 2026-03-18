package com.mercedesbenz.om.common.dto;

import static org.apache.commons.lang3.StringUtils.isEmpty;
import static org.apache.commons.lang3.StringUtils.isNotEmpty;

import com.fasterxml.jackson.annotation.JsonIgnore;

public record CommissionNumberRange(String start, String end) {

	@JsonIgnore
	public boolean isSingleElement() {
		  return isNotEmpty(this.start) && isEmpty(end);
	}
}
