package com.mercedesbenz.om.common.order.status;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static com.mercedesbenz.om.common.order.status.ConfigChecker.areOptionsAndApprovedOptionsNotEqual;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConfigCheckerTest {

    Order mockOrder(){
        //A, B, D Visible
        //C, E Hidden
        var options = new ArrayList<>(Arrays.asList(
                getVehicleConfigurationEquipmentFor("A",false),
                getVehicleConfigurationEquipmentFor("B",false),
                getVehicleConfigurationEquipmentFor("C",true),
                getVehicleConfigurationEquipmentFor("D",false),
                getVehicleConfigurationEquipmentFor("E",true)));

        return Order.builder()
                .vehicleConfiguration(VehicleConfiguration.builder().vehicleConfigurationEquipments(options).build())
                .approvedConfig(VehicleConfiguration.builder().vehicleConfigurationEquipments(new ArrayList<>(options)).build())
                .build();
    }

    @Test
    void should_checkOptionNotEqual_whenReplicationRemovesVisibleOption(){
        Order order = mockOrder();
        order.getVehicleConfiguration().getVehicleConfigurationEquipments().remove(0);
        assertTrue(areOptionsAndApprovedOptionsNotEqual(order));
    }

    @Test
    void should_checkOptionEqual_whenReplicationRemovesHiddenOption(){
        Order order = mockOrder();
        order.getVehicleConfiguration().getVehicleConfigurationEquipments().remove(2);
        assertFalse(areOptionsAndApprovedOptionsNotEqual(order));
    }

    @Test
    void should_checkOptionsNotEqual_whenReplicationRemovesVisibleAndHiddenOption(){
        Order order = mockOrder();
        order.getVehicleConfiguration().getVehicleConfigurationEquipments().remove(0);
        order.getVehicleConfiguration().getVehicleConfigurationEquipments().remove(2);
        assertTrue(areOptionsAndApprovedOptionsNotEqual(order));
    }

    private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipmentFor(String code, Boolean hidden) {
        return VehicleConfigurationEquipmentDto.builder()
                .code(code)
                .hidden(hidden)
                .build();
    }

}
