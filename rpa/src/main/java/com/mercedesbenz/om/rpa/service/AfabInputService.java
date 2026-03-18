package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.dto.ordertransmission.OrderTransmission;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.BrandName;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import com.mercedesbenz.om.rpa.enumeration.AfabSelector;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AfabInputService {

  private final BrandOrderInfoService brandOrderInfoService;

  public void addBrandData(Order order, Map<String, Object> inputData) {
    BrandAdditionalOrderInfo brandAdditionalOrderInfo = brandOrderInfoService.getOrderTransmissionSettings(order.getBrand().getId());
    if(Objects.isNull(brandAdditionalOrderInfo))
      return;
    OrderTransmission brandOrderInfo = brandAdditionalOrderInfo.getOrderTransmission();
    addCustomerData(inputData, brandOrderInfo);
    addCustomerModelName(inputData, brandOrderInfo, order);
    addBbuse(inputData, brandOrderInfo);
    addQuantityDiscountNumber(inputData, brandOrderInfo);
    addStockCode(inputData, brandOrderInfo);
    addIndicationOfDeliveryDate(inputData, brandOrderInfo);
    addRegCertControl(inputData, brandOrderInfo);
    addRecipientRegCert(inputData, brandOrderInfo);
  }
  
  private static void addCustomerData(Map<String, Object> inputData, OrderTransmission brandOrderInfo) {
    inputData.put(AfabSelector.COMPANY_NAME.getName(), brandOrderInfo.getCompanyName());
    inputData.put(AfabSelector.CUSTOMER_STREET.getName(), brandOrderInfo.getStreet());
    inputData.put(AfabSelector.CUSTOMER_ZIP_CODE.getName(), brandOrderInfo.getPostCode());
    inputData.put(AfabSelector.CUSTOMER_PO_BOX.getName(), brandOrderInfo.getPoBox());
    inputData.put(AfabSelector.CUSTOMER_CITY.getName(), brandOrderInfo.getCity());
    inputData.put(AfabSelector.CUSTOMER_COUNTRY.getName(), brandOrderInfo.getCountry().getCode());
  }

  private static void addCustomerModelName(Map<String, Object> inputData, OrderTransmission brandOrderInfo, Order order) {
    if(BooleanUtils.isTrue(brandOrderInfo.getIsPortfolioModelName()))
    {
      inputData.put(AfabSelector.CUSTOMER_MODEL_NAME.getName(), order.getCustomerModelName());
      inputData.put(AfabSelector.MODEL_NAME_ORDER_ID.getName(), order.getCustomerModelName());
    }
    else
      inputData.put(AfabSelector.MODEL_NAME_ORDER_ID.getName(), order.getExternalOrderId());
  }

  private static void addBbuse(Map<String, Object> inputData, OrderTransmission brandOrderInfo) {
    inputData.put(AfabSelector.BB_USE.getName(), Objects.nonNull(brandOrderInfo.getBbUse()) ?
            brandOrderInfo.getBbUse().getBbUse() : null);
  }

  private static void addQuantityDiscountNumber(Map<String, Object> inputData, OrderTransmission brandOrderInfo) {
    inputData.put(AfabSelector.QTY_DISC_NUMBER.getName(), brandOrderInfo.getQuantityDiscountNumber());
  }

  private static void addStockCode(Map<String, Object> inputData, OrderTransmission brandOrderInfo) {
    inputData.put(AfabSelector.STOCK_CODE.getName(), Objects.nonNull(brandOrderInfo.getStockCode()) ?
            brandOrderInfo.getStockCode().getStockCode() : null);
  }

  private static void addIndicationOfDeliveryDate(Map<String, Object> inputData, OrderTransmission brandOrderInfo) {
    inputData.put(AfabSelector.INDICATION_OF_DELIVERY_DATE.getName(), Objects.nonNull(brandOrderInfo.getIndicationOfDeliveryDate()) ?
            brandOrderInfo.getIndicationOfDeliveryDate().getCode() : null);
  }

  private static void addRegCertControl(Map<String, Object> inputData, OrderTransmission brandOrderInfo) {
    inputData.put(AfabSelector.REG_CERT_CONTROL.getName(), Objects.nonNull(brandOrderInfo.getRegistrationCertControl()) ?
            brandOrderInfo.getRegistrationCertControl().getCode() : null);
  }

  private static void addRecipientRegCert(Map<String, Object> inputData, OrderTransmission brandOrderInfo) {
    inputData.put(AfabSelector.RECIPIENT_REG_CERT.getName(), brandOrderInfo.getRegistrationCertRecipient());
  }
}
