package com.mercedesbenz.om.common.dto.notification.count;

import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import lombok.Data;

import static com.mercedesbenz.om.common.entity.enumerated.StatusState.*;

@Data
public class SODCount {
    private Integer newOrderRequestReceived;
    private Integer invalidOrder;
    private Integer vehicleNotBuildable;
    private Integer orderTransmissionFailed;
    private Integer configChanged;
    private Integer deliveryDateChanged;
    private Integer newDealRequired;
    private Integer gcPending;
    private Integer validationFailed;
    private Integer workBox;
    private Integer factoryOrderNotConfirmed;
    private Integer ammendmentDeclined;
    
    
    public SODCount() {
        this.newOrderRequestReceived = 0;
        this.invalidOrder = 0;
        this.vehicleNotBuildable = 0;
        this.orderTransmissionFailed = 0;
        this.configChanged = 0;
        this.deliveryDateChanged = 0;
        this.newDealRequired = 0;
        this.gcPending = 0;
        this.validationFailed = 0;
        this.workBox = 0;
        this.factoryOrderNotConfirmed = 0;
        this.ammendmentDeclined = 0;
        
    }

    public void process(StatusState state) {
        if(state == NEW_ORDER_REQUEST_RECEIVED) {
            newOrderRequestReceived++;
        } else if(state == INVALID_ORDER) {
            invalidOrder++;
        } else if(state == NOT_BUILDABLE) {
            vehicleNotBuildable++;
        } else if(state == TRANSMISSION_FAILED) {
            orderTransmissionFailed++;
        } else if(state == CONFIG_CHANGED) {
            configChanged++;
        } else if(state == DELIVERY_DATE_CHANGED) {
            deliveryDateChanged++;
        } else if(state == NEW_DEAL_REQUIRED) {
        	newDealRequired++;
        } else if (state == GC_PENDING) {
        	gcPending++;
        } else if (state == VALIDATION_FAILED) {
        	validationFailed++;
        } else if (state == WORKBOX) {
        	workBox++;
        } else if (state == FACTORY_ORDER_NOT_CONFIRMED) {
        	factoryOrderNotConfirmed++;
        }  else if (state == AMENDMENT_DECLINED) {
        	ammendmentDeclined++;
        } 
        
    }
}
