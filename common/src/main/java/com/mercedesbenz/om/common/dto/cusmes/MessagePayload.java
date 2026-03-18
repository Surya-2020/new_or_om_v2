package com.mercedesbenz.om.common.dto.cusmes;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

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
public class MessagePayload {

	private Customer customer;
	private String freeText;
	private String commissionNumber;
	private String orderReference;
	private String freeTextSMS;
	private String freeTextPush;
	private Offer offer;
	private String testLink;
	private List<OrderPayload> order;
	private String brandName;
}
