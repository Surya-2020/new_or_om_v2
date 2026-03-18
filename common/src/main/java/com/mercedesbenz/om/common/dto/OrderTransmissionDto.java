package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.dto.ordertransmission.OrderInfoMetadata;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderTransmission;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class OrderTransmissionDto {
    private OrderTransmission orderTransmission;
    private OrderInfoMetadata orderInfoMetadata;
}
