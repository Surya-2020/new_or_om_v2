package com.mercedesbenz.om.common.view.enumeration;

import lombok.Getter;

@Getter
public enum OrderAmendmentViewEnum {
    ORDER_AMENDMENT("ORDER_AMENDMENT"),
    TYPE_CHANGE_AMENDMENT("TYPE_CHANGE_AMENDMENT"),
    CONFIG_CHANGE_AMENDMENT("CONFIG_CHANGE_AMENDMENT"),
    CUSTOMER_INFO_AMENDMENT("CUSTOMER_INFO_AMENDMENT");

    private final String value;

    OrderAmendmentViewEnum(String value) {
        this.value = value;
    }

}
