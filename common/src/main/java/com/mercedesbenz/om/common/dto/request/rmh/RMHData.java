package com.mercedesbenz.om.common.dto.request.rmh;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RMHData {
    @NotNull
    private String customerNumber;

    @NotNull
    @NotEmpty
    @JacksonXmlProperty(localName = "deliveryLocation")
    @JacksonXmlElementWrapper(localName = "deliveryLocations")
    private List<DeliveryLocation> catalogDeliveryLocations;
}
