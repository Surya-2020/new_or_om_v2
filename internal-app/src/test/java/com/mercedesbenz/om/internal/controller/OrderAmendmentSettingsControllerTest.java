package com.mercedesbenz.om.internal.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.OrderAmendmentSettingsDto;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.service.OrderAmendmentSettingsService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.OrderAmendmentSettingsController;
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
class OrderAmendmentSettingsControllerTest extends AbstractControllerTest {

    public static final String API_UTIL_V_1 = "/api/order-amendment-settings/v1";
    private static final long BRAND_ID = 3L;
    @Autowired
    private final Gson gson = new Gson();
    @Mock
    private OrderAmendmentSettingsService orderAmendmentSettingsService;

    @Override
    public Object getController() {
        return new OrderAmendmentSettingsController(orderAmendmentSettingsService);
    }

    @Test
    void getOrderAmendmentSettingsTest() throws Exception {
        var orderAmendmentSettings = mock();
        when(orderAmendmentSettingsService.getOrderAmendmentSettings(BRAND_ID))
                .thenReturn(orderAmendmentSettings);
        mockMvc.perform(get(API_UTIL_V_1 )
                        .param("brandId", String.valueOf(BRAND_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deltaWeightChange").value(false))
                .andExpect(jsonPath("$.configurationFreezePoint").value(-14));;
    }

    @Test
    void updateOrderAmendmentSettingsTest() throws Exception {
        var orderSettingsCaptor = forClass(OrderAmendmentSettings.class);
        var brandIdCaptor = forClass(Long.class);
        var orderAmendmentSettingsDto = mockDto();
        when(orderAmendmentSettingsService.updateOrderAmendmentSettings(any(), any()))
                .thenReturn(10L);
        mockMvc.perform(put(API_UTIL_V_1)
                        .param("brandId", String.valueOf(BRAND_ID))
                        .content(gson.toJson(orderAmendmentSettingsDto))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(10L));
        verify(orderAmendmentSettingsService, times(1))
                .updateOrderAmendmentSettings(orderSettingsCaptor.capture(), brandIdCaptor.capture());
        assertEquals(BRAND_ID, brandIdCaptor.getValue());
        assertEquals(false, orderSettingsCaptor.getValue().getNstChange());
        assertEquals(-14, orderSettingsCaptor.getValue().getCustomerInfoFreezePoint());
    }

    private OrderAmendmentSettings mock() {
        return OrderAmendmentSettings.builder()
                .id(1L)
                .deltaWeightChange(false)
                .colorCodeChange(false)
                .optionsCodeChange(false)
                .configurationFreezePoint(-14)
                .externalOrderIdChange(false)
                .customerInfoFreezePoint(-14)
                .nstChange(false)
                .steeringChange(false)
                .wheelbaseChange(false)
                .typeFreezePoint(-14)
                .build();
    }
    private OrderAmendmentSettingsDto mockDto() {
        return OrderAmendmentSettingsDto.builder()
                .deltaWeightChange(false)
                .colorCodeChange(false)
                .optionsCodeChange(false)
                .configurationFreezePoint(-14)
                .externalOrderIdChange(false)
                .customerInfoFreezePoint(-14)
                .nstChange(false)
                .steeringChange(false)
                .wheelbaseChange(false)
                .typeFreezePoint(-14)
                .build();
    }

}