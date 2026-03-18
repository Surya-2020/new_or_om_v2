package com.mercedesbenz.om.common.dto.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JacksonXmlRootElement(localName = "order")
public class ApiV1RmhOrderResponse {

    @Valid
    @NotNull
    @JsonProperty("RMHData")
    private RMHData rmhData;

    @Valid
    @NotNull
    private OrderData orderData;
}


