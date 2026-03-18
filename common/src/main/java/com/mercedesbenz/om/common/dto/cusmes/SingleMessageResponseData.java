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
public class SingleMessageResponseData {
	private String elementId;
	private String messageId;
	private ResponseStatusData status;
	private List<RenderingData> renderings;
	private List<AttachedFileData> attachedFiles;
}
