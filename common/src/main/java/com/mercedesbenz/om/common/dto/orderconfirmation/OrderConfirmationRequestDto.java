package com.mercedesbenz.om.common.dto.orderconfirmation;

import java.util.List;

import com.mercedesbenz.om.common.dto.CommissionNumberRange;
import com.mercedesbenz.om.common.dto.ExternalOrderId;
import com.mercedesbenz.om.common.dto.OrderDateRange;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderConfirmationRequestDto {

	private List<CommissionNumberRange> commissionNumRange;
	private OrderDateRange orderDateRange;
	private List<ExternalOrderId> externalOrderId;

}
