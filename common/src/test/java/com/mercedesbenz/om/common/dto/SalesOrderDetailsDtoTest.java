package com.mercedesbenz.om.common.dto;

import static org.junit.jupiter.api.Assertions.*;

import static java.util.Collections.emptyList;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.Color;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

class SalesOrderDetailsDtoTest {

    @Test
    void shouldCreateFromOrder() {
        // given
        String registrationCertificateDispatchDate = "2020-12-25";
        Order order = getOrderFor(registrationCertificateDispatchDate);
        // when
        SalesOrderDetailsDto result = SalesOrderDetailsDto.fromOrder(order, true);
        // then
        assertEquals(
                "25.12.2020", result.getFactoryData().getRegistrationCertificateDispatchDate());
    }

    private static Order getOrderFor(String registrationCertificateDispatchDate) {
        return Order.builder()
            .brand(Brand.builder().build())
                .registrationCertificateDispatchDate(
                        LocalDate.parse(registrationCertificateDispatchDate))
                .vehicleConfiguration(
                        VehicleConfiguration.builder()
                                .vehicleConfigurationEquipments(emptyList())
                                .build())
                .status(OrderStatus.builder().color(Color.GREY).build())
                .baseVehiclePrice(BigDecimal.ONE)
                .discountBaseVehicle(0.05)
                .discountEquipment(0.01)
                .build();
    }
}
