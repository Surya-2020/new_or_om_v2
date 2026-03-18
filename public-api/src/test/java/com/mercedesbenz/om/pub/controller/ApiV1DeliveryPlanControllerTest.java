package com.mercedesbenz.om.pub.controller;

import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.entity.DeliveryPlan;
import com.mercedesbenz.om.common.service.DeliveryPlanService;
import com.mercedesbenz.om.pub.common.AbstractControllerTest;
import com.mercedesbenz.om.pub.config.MockedDataSource;
import com.mercedesbenz.om.pub.contoller.ApiV1DeliveryPlanController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class ApiV1DeliveryPlanControllerTest extends AbstractControllerTest {

    public static final String API_V_1_DELIVERY_PLAN = "/api/v1/delivery-plan";
    private static final String AUTHORITY = "EURA MOBIL";
    private static final long VERSION = 1L;

    @Mock
    private DeliveryPlanService deliveryPlanService;

    @Override
    public Object getController() {
        return new ApiV1DeliveryPlanController(deliveryPlanService);
    }

    @Test
    @WithMockUser(authorities = {AUTHORITY})
    void findByYearTest() throws Exception {
        var responseMock = responseMock();
        when(deliveryPlanService.findByYearAndVersionAndCustomerNumber(2024, VERSION, AUTHORITY))
                .thenReturn(List.of(responseMock));
        mockMvc.perform(get(API_V_1_DELIVERY_PLAN)
                        .param("year", String.valueOf(2024))
                        .param("version", String.valueOf(VERSION))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].year").value(2024));
        verify(deliveryPlanService, times(1))
                .findByYearAndVersionAndCustomerNumber(2024, VERSION, AUTHORITY);
    }

    @Test
    @WithMockUser(authorities = {AUTHORITY})
    void approveTest() throws Exception {
        when(deliveryPlanService.approve(VERSION, AUTHORITY))
                .thenReturn(VERSION);
        mockMvc.perform(post(API_V_1_DELIVERY_PLAN + "/1/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.version").value(VERSION));
        verify(deliveryPlanService, times(1))
                .approve(VERSION, AUTHORITY);
    }

    private DeliveryPlan responseMock() {
        return DeliveryPlan.builder()
                .year(2024)
                .build();
    }
}
