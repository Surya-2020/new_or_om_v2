package com.mercedesbenz.om.rpa.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AfabSelector {
    COMPANY_NAME("companyName"),
    CUSTOMER_STREET("customerStreet"),
    CUSTOMER_ZIP_CODE("customerZipCode"),
    CUSTOMER_PO_BOX("poBox"),
    CUSTOMER_CITY("customerCity"),
    CUSTOMER_COUNTRY("customerCountry"),
    CUSTOMER_MODEL_NAME("customerModelName"),
    MODEL_NAME_ORDER_ID("modelNameOrderId"),
    BB_USE("abhUse"),
    QTY_DISC_NUMBER("volumeDiscountNo"),
    STOCK_CODE("stockCode"),
    INDICATION_OF_DELIVERY_DATE("indicationOfDeliveryDate"),
    REG_CERT_CONTROL("regCertControl"),
    RECIPIENT_REG_CERT("recipientRegCert");
    private final String name;
}