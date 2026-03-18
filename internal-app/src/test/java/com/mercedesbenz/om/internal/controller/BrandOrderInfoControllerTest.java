package com.mercedesbenz.om.internal.controller;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.OrderTransmissionDto;
import com.mercedesbenz.om.common.dto.ordertransmission.CountryInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderInfoMetadata;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderTransmission;
import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.BrandOrderInfoController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class BrandOrderInfoControllerTest extends AbstractControllerTest {

    public static final String API_UTIL_V_1 = "/api/order-info/v1/";
    private static final String COMPANY_NAME = "MB";
    private static final String COUNTRY_CODE = "DE";
    private static final long BRAND_ID = 3L;
    private static final String LANGUAGE_CODE = "EN";
    @Autowired
    private final Gson gson = new Gson();
    @Mock
    private BrandOrderInfoService brandOrderInfoService;

    @Override
    public Object getController() {
        return new BrandOrderInfoController(brandOrderInfoService);
    }

    @Test
    void getOrderTransmissionSettingsTest() throws Exception {
        var orderInfoMetadata = getOrderInfoMetadata();
        var brandAdditionalOrderInfo = getBrandAdditionalOrderInfo();
        when(brandOrderInfoService.getOrderTransmissionMetadata(LANGUAGE_CODE))
                .thenReturn(orderInfoMetadata);
        when(brandOrderInfoService.getOrderTransmissionSettings(BRAND_ID))
                .thenReturn(brandAdditionalOrderInfo);
        mockMvc.perform(get(API_UTIL_V_1 + "order-transmission")
                        .param("brandId", String.valueOf(BRAND_ID))
                        .param("languageCode", LANGUAGE_CODE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderTransmission.companyName").value(COMPANY_NAME))
                .andExpect(jsonPath("$.orderInfoMetadata.countryOptions.[0].code").value(COUNTRY_CODE));
    }

    @Test
    void updateOrderTransmissionSettingsTest() throws Exception {
        var orderSettingsCaptor = forClass(BrandAdditionalOrderInfo.class);
        var brandIdCaptor = forClass(Long.class);
        var orderTransmissionDto = getOrderTransmissionDto();
        when(brandOrderInfoService.updateOrderTransmissionSettings(any(), any()))
                .thenReturn(10L);
        mockMvc.perform(put(API_UTIL_V_1 + "order-transmission")
                        .param("brandId", String.valueOf(BRAND_ID))
                        .content(gson.toJson(orderTransmissionDto))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(10L));
        verify(brandOrderInfoService, times(1))
                .updateOrderTransmissionSettings(orderSettingsCaptor.capture(), brandIdCaptor.capture());

        assertEquals(BRAND_ID, brandIdCaptor.getValue());
        assertEquals(COMPANY_NAME, orderSettingsCaptor.getValue().getOrderTransmission().getCompanyName());
    }

    OrderTransmissionDto getOrderTransmissionDto() {
        return OrderTransmissionDto.builder()
                .orderTransmission(OrderTransmission.builder()
                        .companyName(COMPANY_NAME)
                        .build())
                .build();
    }

    BrandAdditionalOrderInfo getBrandAdditionalOrderInfo() {
        return BrandAdditionalOrderInfo.builder()
                .orderTransmission(OrderTransmission.builder()
                        .companyName(COMPANY_NAME)
                        .build())
                .build();
    }

    OrderInfoMetadata getOrderInfoMetadata() {
        return OrderInfoMetadata.builder()
                .countryOptions(List.of(
                        CountryInfo.builder()
                                .code(COUNTRY_CODE)
                                .build()
                ))
                .build();
    }
}