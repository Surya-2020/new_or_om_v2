package com.mercedesbenz.om.common.dto.notification.order;

import com.mercedesbenz.om.common.dto.notification.BrandDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    private Long id;
    private BrandDto brand;
    private OrderStatusDto status;

    public OrderDto(Long id, Brand brand, OrderStatus status) {
        this.id = id;
        this.brand = BrandDto.builder()
                .id(brand.getId())
                .build();
        this.status = OrderStatusDto.builder()
                .id(status.getId())
                .state(status.getState())
                .build();
    }
}
