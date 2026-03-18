package com.mercedesbenz.om.common.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryLocationCreateRequest {
    private Long id;
    private String tosKey;
    private String deliveryLocation;
    private Long brandId;
    @Size(min = 4, max = 9)
    private String baumuster;
}
