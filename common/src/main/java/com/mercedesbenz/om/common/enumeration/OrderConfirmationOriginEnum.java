package com.mercedesbenz.om.common.enumeration;

import java.util.Arrays;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OrderConfirmationOriginEnum {

	COMMISSION_NUMBER_RANGE(1),
	ORDER_DATE_RANGE(2), 
	EXTERNAL_ORDER_ID_RANGE(3);

	private final int id;

	public static OrderConfirmationOriginEnum valueOf(int id) {
		return Arrays.stream(OrderConfirmationOriginEnum.values())
				.filter(orderConfirmationOriginEnum -> id == orderConfirmationOriginEnum.getId())
				.findFirst().orElse(null);
	}
}
