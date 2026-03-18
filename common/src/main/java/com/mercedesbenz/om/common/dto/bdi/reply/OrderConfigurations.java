package com.mercedesbenz.om.common.dto.bdi.reply;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
public class OrderConfigurations{
    public String baumuster;
    public List<OrderConfigEquipment> orderConfigEquipments;
    public String orderId;

}