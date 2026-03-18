package com.mercedesbenz.om.common.dto.cusmes;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.contingency.AllocationsDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressData {
	private ChannelEnumAll channel;
	private String value;
	private String valueType;
	private AddressDataDirection direction;
	private AddressDataUsage usage;
}
