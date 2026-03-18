package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)
public class Costbucket {

	@JsonProperty(value = "costbucketstandardcondtype")
	@JacksonXmlProperty(localName = "costbucketstandardcondtype")
	private String standardCondType;
	@JsonProperty(value = "costbucketstandardtitle")
	@JacksonXmlProperty(localName = "costbucketstandardtitle")
	private String standardTitle;
	@JsonProperty(value = "costbucketstandardamount")
	@JacksonXmlProperty(localName = "costbucketstandardamount")
	private Double standardAmount;
}
