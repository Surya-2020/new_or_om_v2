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
public class BaseMessageData {

	private List<ChannelEnumAll> listOfOutputChannels;
	private LocalizationData localization;
	private MessageTypeData messageType;
	private PayloadData basePayload;
	private List<AttachmentProvided> attachmentsProvided;
	private List<AttachmentCmsGenerated> attachmentsCmsGenerated;
	private MessageControlParameters messageControlParameters;
}
