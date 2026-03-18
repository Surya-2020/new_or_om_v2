package com.mercedesbenz.om.internal.controller;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.CreateOrderRequestDto;
import com.mercedesbenz.om.common.property.DelasProperty;
import com.mercedesbenz.om.common.service.CusmesService;
import com.mercedesbenz.om.common.service.DelasService;
import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.UtilityController;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;


@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class UtilityControllerTest extends AbstractControllerTest {

    public static final String API_UTIL_V_1 = "/api/util/v1/";
    private static final long ID = 1111_1111L;
    private static final long BRAND_ID = 1L;
    private static final List<Long> PORTFOLIO_IDS = List.of(1L, 2L);
    private static final List<String> COMMISSION_NUMBERS = List.of("1", "2");
    @Autowired
    private final Gson gson = new Gson();
    @Mock
    private OrderService orderService;
    @Mock
    private MasterDataService masterDataService;
    @Mock
    private DelasService delasService;
    @Mock
    private CusmesService cusmesService;
    @Mock
	private  DelasProperty delasProperty;

    @Override
    public Object getController() {
        return new UtilityController(orderService, null,null,masterDataService,delasService,cusmesService,delasProperty);
    }

    @Test
    void findByIdTest_orderRequestCreateApiEnabled() throws Exception {
        var controller = new UtilityController(orderService,null,null, masterDataService,delasService,cusmesService,delasProperty);
        controller.orderRequestCreateApiEnabled = true;
        this.mockMvc = standaloneSetup(controller)
                .alwaysDo(print())
                .build();
        var createOrderReq = CreateOrderRequestDto.builder()
                .externalReferenceNumber("Ex000434")
                .build();
        when(orderService.createOrderRequest(ID))
                .thenReturn(createOrderReq);
        mockMvc.perform(get(API_UTIL_V_1 + "create-order-request")
                        .param("portfolioId", String.valueOf(ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.externalReferenceNumber").value("Ex000434"));
    }

    @Test
    void findByIdTest_orderRequestCreateApiDisabled() throws Exception {
        mockMvc.perform(get(API_UTIL_V_1 + "create-order-request")
                        .param("portfolioId", String.valueOf(ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isForbidden());
        verify(orderService, never()).createOrderRequest(ID);
    }
    
    @Test
    void getPdfdocument() throws Exception {
        mockMvc.perform(get(API_UTIL_V_1 + "pdf-document")
                        .param("commissionNumbers", String.valueOf(ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().is4xxClientError());
       
    }

    @Test
    void updateMasterDataTest() throws Exception {
        doNothing().when(masterDataService)
                .updateMasterData(BRAND_ID, PORTFOLIO_IDS);

        mockMvc.perform(post(API_UTIL_V_1 + "update-master-data")
                        .param("brandId", String.valueOf(BRAND_ID))
                        .content(gson.toJson(PORTFOLIO_IDS))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }


    @Test
    void updateOrdersTest() throws Exception {
        doNothing().when(orderService)
                .updateOrders(BRAND_ID, COMMISSION_NUMBERS);

        mockMvc.perform(post(API_UTIL_V_1 + "update-order")
                        .param("brandId", String.valueOf(BRAND_ID))
                        .content(gson.toJson(COMMISSION_NUMBERS))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }
}