package com.mercedesbenz.om.common.dto.notification.order;

import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusDto {
    private Long id;
    private StatusState state;
}
