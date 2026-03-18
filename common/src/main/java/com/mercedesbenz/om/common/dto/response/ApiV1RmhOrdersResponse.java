package com.mercedesbenz.om.common.dto.response;


import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JacksonXmlRootElement(localName = "orderList")
public class ApiV1RmhOrdersResponse {
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<ApiV1RmhOrderResponse> order;
}
