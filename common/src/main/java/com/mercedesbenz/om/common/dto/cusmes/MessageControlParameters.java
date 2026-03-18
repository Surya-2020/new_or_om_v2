package com.mercedesbenz.om.common.dto.cusmes;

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
public class MessageControlParameters {

	private Boolean noReply;
	private Boolean suppressNotify;
	private Boolean forceNotify;
	private Boolean seqBestEffortSending;
	private Boolean stopAfterFirstSentChannel;
	private Boolean cleanChannelsByAddress;
	private Boolean cleanChannelsByTemplateExistence;
	private Boolean removeBlockedAddresses;
}
