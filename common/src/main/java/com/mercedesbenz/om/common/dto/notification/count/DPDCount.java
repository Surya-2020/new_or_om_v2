package com.mercedesbenz.om.common.dto.notification.count;

import lombok.Data;

@Data
public class DPDCount {
    private Boolean newDeliveryPlanSent;
    private Boolean newDeliveryPlanChangeRequestSent;
    private Boolean newDeliveryPlanApproved;
    public DPDCount() {
        this.newDeliveryPlanSent = false;
        this.newDeliveryPlanChangeRequestSent = false;
        this.newDeliveryPlanApproved = false;
    }
}
