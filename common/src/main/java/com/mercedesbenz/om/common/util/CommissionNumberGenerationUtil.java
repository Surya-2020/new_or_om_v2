package com.mercedesbenz.om.common.util;

import com.mercedesbenz.om.common.entity.Order;

import java.util.List;
import java.util.Objects;

import static java.lang.Long.parseLong;
import static java.lang.String.format;


public class CommissionNumberGenerationUtil {

    public static String assignCommissionNumbersSixt(String vehicleCommissionNumber, List<Order> vehicleOrders) {
        for(int orderCount=0; orderCount<vehicleOrders.size(); orderCount++)
            vehicleOrders.get(orderCount).setNumber(calculateNewCommissionNumber(orderCount, vehicleCommissionNumber));
        return calculateNewCommissionNumber(vehicleOrders.size(), vehicleCommissionNumber);
    }

    public static String calculateNewCommissionNumber(int orderCount, String vehicleCommissionNumber) {
        if(Objects.isNull(vehicleCommissionNumber))
            return null;
        if(orderCount==0)
            return vehicleCommissionNumber;
        else
            return vehicleCommissionNumber.substring(0,5) + format("%05d", (parseLong(vehicleCommissionNumber.substring(5)) + orderCount)) ;
    }

}
