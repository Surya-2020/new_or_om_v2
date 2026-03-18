package com.mercedesbenz.om.pub.controller;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfiguration;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.TaxDto;
import com.mercedesbenz.om.common.dto.request.rmh.*;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.pub.common.AbstractControllerTest;
import com.mercedesbenz.om.pub.config.MockedDataSource;
import com.mercedesbenz.om.pub.contoller.ApiV1RmhOrderController;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class ApiV1RmhOrderControllerTest extends AbstractControllerTest {

    public static final String API_V_1_RMH_ORDER = "/rmh/api/v1/order";

    private static final long ID = 1111_1111L;
    private static final String COMMENT = "comment";
    private static final Double DISCOUNT_BASE_VEHICLE = 100.0d;
    private static final Double DISCOUNT_EQUIPMENT = 101.0d;
    private static final double BASE_VEHICLE_PRICE = 150.33;
    private static final String CONSUMING_MARKET = "Europe";
    private static final Boolean IS_VALID = Boolean.FALSE;
    private static final String EXTERNAL_REFERENCE_NUMBER = "EU_01";

    private static final String CUSTOMER_NUMBER = "11_22_EURA_MOBIL_de";

    @Autowired
    private final XmlMapper xmlMapper = new XmlMapper();

    @Mock
    private OrderService orderService;
    @Mock
    private SystemStatusService systemStatusService;

    @Override
    public Object getController() {
        return new ApiV1RmhOrderController(orderService, systemStatusService);
    }

    @Test
    @WithMockUser(authorities = {CUSTOMER_NUMBER})
    void findAllByExternalReferenceNumberTest() throws Exception {
        var extRefNum = "Test-Ext";
        var order = mock();
        when(orderService.findAllByExternalReferenceNumberAndVisible(extRefNum, true, CUSTOMER_NUMBER))
                .thenReturn(List.of(order));
        mockMvc.perform(get(API_V_1_RMH_ORDER)
                        .param("externalReferenceNumber", extRefNum)
                        .contentType(MediaType.APPLICATION_XML)
                        .accept(MediaType.APPLICATION_XML_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isOk());
        verify(orderService, times(1))
                .findAllByExternalReferenceNumberAndVisible(extRefNum, true, CUSTOMER_NUMBER);
    }

    @Test
    @WithMockUser(authorities = {CUSTOMER_NUMBER})
    void findByNumberTest() throws Exception {
        var order = mock();
        var requestMock = requestMock();
        when(orderService.findByNumberAndVisible("1000", CUSTOMER_NUMBER, true))
                .thenReturn(order);
        mockMvc.perform(get(API_V_1_RMH_ORDER + "/1000")
                        .contentType(MediaType.APPLICATION_XML)
                        .content(xmlMapper.writeValueAsString(requestMock))
                        .accept(MediaType.APPLICATION_XML_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isOk());
        verify(orderService, times(1))
                .findByNumberAndVisible("1000", CUSTOMER_NUMBER, true);
    }

    @Test
    @WithMockUser(authorities = {CUSTOMER_NUMBER})
    void createTest() throws Exception {
        var order = mock();
        var requestMock = requestMock();
        when(orderService.create(anyString(), any(ApiV1RmhOrderRequest.class)))
                .thenReturn(order);
        mockMvc.perform(post(API_V_1_RMH_ORDER)
                        .contentType(MediaType.APPLICATION_XML)
                        .content(xmlMapper.writeValueAsString(requestMock))
                        .accept(MediaType.APPLICATION_XML_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isCreated());
        var strCaptor = ArgumentCaptor.forClass(String.class);
        var objCaptor = ArgumentCaptor.forClass(ApiV1RmhOrderRequest.class);
        verify(orderService, times(1)).create(strCaptor.capture(), objCaptor.capture());
        assertEquals(CUSTOMER_NUMBER, strCaptor.getValue());
        assertEquals("Test-CN", objCaptor.getValue().getRmhData().getCustomerNumber());
    }


    private ApiV1RmhOrderRequest requestMock() {
        return ApiV1RmhOrderRequest.builder()
                .rmhData(RMHData.builder()
                        .customerNumber("Test-CN")
                        .catalogDeliveryLocations(List.of(DeliveryLocation.builder()
                                        .destinationKey("Test-Key")
                                .build()))
                        .build())
                .orderData(OrderData.builder()
                        .externalOrderId("Test-Id")
                        .baseVehicleOptions(List.of(BaseVehicleOption.builder()
                                        .baseVehicleOptionsCode("Test-Code")
                                        .baseVehicleOptionsPrice(Price.builder()
                                                .amount(0d)
                                                .unit("EUR")
                                                .build())
                                        .discountable(false)
                                .build()))
                        .build())
                .build();
    }

    private Order mock() {
        return Order.builder()
                .id(ID)
                .vehicleConfiguration(VehicleConfiguration.builder()
                        .vehicleConfigurationEquipments(new ArrayList<>())
                        .build())
                .discountBaseVehicle(DISCOUNT_BASE_VEHICLE)
                .discountEquipment(DISCOUNT_EQUIPMENT)
                .consumingMarket(CONSUMING_MARKET)
                .baseVehiclePrice(BigDecimal.valueOf(BASE_VEHICLE_PRICE))
                .externalReferenceNumber(EXTERNAL_REFERENCE_NUMBER)
                .isValid(IS_VALID)
                .active(OmConstants.ACTIVE)
                .comment(COMMENT)
                .deliveryLocation(com.mercedesbenz.om.common.entity.DeliveryLocation.builder()
                        .tosKey("A406T")
                        .build())
                .addedOptions(List.of(VehicleConfigurationEquipmentDto.builder()
                        .name("B06R")
                        .code("B51")
                        .codeType("9")
                        .priceInformation(PriceInformationDto.builder()
                                .price(10d)
                                .netPrice(15d)
                                .currency("EUR")
                                .taxes(List.of(TaxDto.builder()
                                        .charge(5d)
                                        .build()))
                                .build())
                        .build())
                )
                .build();
    }
}
