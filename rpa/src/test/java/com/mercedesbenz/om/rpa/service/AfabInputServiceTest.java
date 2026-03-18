
package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.dto.ordertransmission.*;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mercedesbenz.om.rpa.enumeration.AfabSelector;
import org.checkerframework.checker.units.qual.A;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AfabInputServiceTest {

  @Mock
  private BrandOrderInfoService brandOrderInfoService;
  @InjectMocks
  private AfabInputService service;


  @Test
  void whenBrandTransmissionSettings_thenReturnEnrichedData() {
    Order order = mockOrder();
    when(brandOrderInfoService.getOrderTransmissionSettings(order.getBrand().getId()))
            .thenReturn(mockOrderTransmission());
    Map<String, Object> inputData = new HashMap<>();
    inputData.put("tos","AH123");
    service.addBrandData(order, inputData);
    assertEquals("company name", inputData.get(AfabSelector.COMPANY_NAME.getName()));
    assertEquals("street 1", inputData.get(AfabSelector.CUSTOMER_STREET.getName()));
    assertEquals("po code", inputData.get(AfabSelector.CUSTOMER_ZIP_CODE.getName()));
    assertEquals("city 1", inputData.get(AfabSelector.CUSTOMER_CITY.getName()));
    assertEquals("1", inputData.get(AfabSelector.CUSTOMER_COUNTRY.getName()));
    assertEquals("qty disc", inputData.get(AfabSelector.QTY_DISC_NUMBER.getName()));
    assertEquals("code indication", inputData.get(AfabSelector.INDICATION_OF_DELIVERY_DATE.getName()));
    assertEquals("dispatch code", inputData.get(AfabSelector.REG_CERT_CONTROL.getName()));
    assertEquals("reg cert recipient", inputData.get(AfabSelector.RECIPIENT_REG_CERT.getName()));
    assertEquals("portfolio name", inputData.get(AfabSelector.CUSTOMER_MODEL_NAME.getName()));
    assertEquals("portfolio name", inputData.get(AfabSelector.MODEL_NAME_ORDER_ID.getName()));
  }

  @Test
  void whenPortfolioModelNameTrue_thenReturnPortfolioName() {
    Order order = mockOrder();
    when(brandOrderInfoService.getOrderTransmissionSettings(order.getBrand().getId()))
            .thenReturn(mockOrderTransmission());
    Map<String, Object> inputData = new HashMap<>();
    inputData.put("tos","AH123");
    service.addBrandData(order, inputData);
    assertEquals("portfolio name", inputData.get(AfabSelector.CUSTOMER_MODEL_NAME.getName()));
    assertEquals("portfolio name", inputData.get(AfabSelector.MODEL_NAME_ORDER_ID.getName()));
  }

  @Test
  void whenPortfolioModelNameTrue_thenReturnExternalOrderId() {
    Order order = mockOrder();
    var orderTransmission = mockOrderTransmission();
    orderTransmission.getOrderTransmission().setIsPortfolioModelName(Boolean.FALSE);
    when(brandOrderInfoService.getOrderTransmissionSettings(order.getBrand().getId()))
            .thenReturn(orderTransmission);
    Map<String, Object> inputData = new HashMap<>();
    inputData.put("tos","AH123");
    service.addBrandData(order, inputData);
    assertNull(inputData.get(AfabSelector.CUSTOMER_MODEL_NAME.getName()));
    assertEquals("EXT ID", inputData.get(AfabSelector.MODEL_NAME_ORDER_ID.getName()));
  }

  private Order mockOrder(){
    return Order.builder()
            .id(1L)
            .customerModelName("portfolio name")
            .externalOrderId("EXT ID")
            .brand(Brand.builder().name("BWFPS").build())
            .build();
  }

  private BrandAdditionalOrderInfo mockOrderTransmission(){
      return BrandAdditionalOrderInfo.builder().orderTransmission(
              OrderTransmission.builder()
            .companyName("company name")
            .street("street 1")
            .postCode("po code")
            .city("city 1")
            .country(CountryInfo.builder().code("1").build())
            .bbUse(CustomerInfo.builder().bbUse("bb use").build())
            .quantityDiscountNumber("qty disc")
            .stockCode(CommercialInfo.builder().stockCode("stock code 1").build())
            .indicationOfDeliveryDate(OrderIndicationDeliveryDate
                    .builder().code("code indication").build())
            .registrationCertControl(FinalDispatchInfo.builder()
                    .code("dispatch code").build())
            .registrationCertRecipient("reg cert recipient")
            .isPortfolioModelName(true)
            .build())
              .build();

  }

}

