package com.mercedesbenz.om.common.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryLocation {
    private String deliveryLocationKey;
    private String deliveryLocationName;
}
