package com.mercedesbenz.om.common.entity.enumerated;

public enum DeliveryPlanType {
    INTERNAL,
    EXTERNAL;

    public static DeliveryPlanType valueOf(boolean isExternal) {
        return isExternal ? EXTERNAL : INTERNAL;
    }
}
