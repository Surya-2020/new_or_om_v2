package com.mercedesbenz.om.pub.controller;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.mercedesbenz.om.common.dto.request.ApiV1BwfpsOrderRequest;
import com.mercedesbenz.om.common.dto.request.bwfps.IDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmPreisIDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.ZdbmVehicleIDoc;
import com.mercedesbenz.om.common.dto.request.bwfps.e1ed.p.E1edp01;
import com.mercedesbenz.om.common.dto.response.ApiV1BwfpsBestlogResponse;
import com.mercedesbenz.om.common.dto.response.ApiV1BwfpsOrderResponse;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.pub.common.AbstractControllerTest;
import com.mercedesbenz.om.pub.config.MockedDataSource;
import com.mercedesbenz.om.pub.contoller.ApiV1BwfpsOrderController;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;

import java.util.ArrayList;

import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class ApiV1BwfpsOrderControllerTest extends AbstractControllerTest {

    public static final String API_V_1_BWFPS = "/bwfps/api/v1/";
    private static final String AUTHORITY = "EURA MOBIL";

    @Mock
    private OrderService orderService;
    @Mock
    private SystemStatusService systemStatusService;
    @Autowired
    private final XmlMapper xmlMapper = new XmlMapper();

    @Override
    public Object getController() {
        return new ApiV1BwfpsOrderController(orderService, systemStatusService);
    }

    @Test
    @WithMockUser(authorities = {AUTHORITY})
    void buildabilityCheckTest() throws Exception {
        var requestMock = requestMock();
        when(orderService.check(anyString(), any(ApiV1BwfpsOrderRequest.class)))
                .thenReturn(responseMock());
        mockMvc.perform(post(API_V_1_BWFPS + "buildability_check")
                        .contentType(MediaType.TEXT_XML)
                        .content(xmlMapper.writeValueAsString(requestMock))
                        .accept(MediaType.TEXT_XML_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isCreated());
        var strCaptor = ArgumentCaptor.forClass(String.class);
        var objCaptor = ArgumentCaptor.forClass(ApiV1BwfpsOrderRequest.class);
        verify(orderService, times(1)).check(strCaptor.capture(), objCaptor.capture());
        assertEquals(AUTHORITY, strCaptor.getValue());
        assertEquals("Test-RefNum", objCaptor.getValue().getIdoc().getE1edp01().getZdbmVehicleIDoc().getHersteller());
    }

    @Test
    @WithMockUser(authorities = {AUTHORITY})
    void createTest() throws Exception {
        var requestMock = requestMock();
        when(orderService.create(anyString(), any(ApiV1BwfpsOrderRequest.class)))
                .thenReturn(orderResponse());
        mockMvc.perform(post(API_V_1_BWFPS + "order")
                        .contentType(MediaType.TEXT_XML)
                        .content(xmlMapper.writeValueAsString(requestMock))
                        .accept(MediaType.TEXT_XML_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isCreated());
        var strCaptor = ArgumentCaptor.forClass(String.class);
        var objCaptor = ArgumentCaptor.forClass(ApiV1BwfpsOrderRequest.class);
        verify(orderService, times(1)).create(strCaptor.capture(), objCaptor.capture());
        assertEquals(AUTHORITY, strCaptor.getValue());
        assertEquals("Test-RefNum", objCaptor.getValue().getIdoc().getE1edp01().getZdbmVehicleIDoc().getHersteller());
    }

    private ApiV1BwfpsBestlogResponse orderResponse() {
        return ApiV1BwfpsBestlogResponse.builder()
                .customerRefNo(100L)
                .build();
    }

    private ApiV1BwfpsOrderResponse responseMock() {
        return ApiV1BwfpsOrderResponse.builder()
                .idoc(getIDoc("Test-RefNum-Response"))
                .build();
    }

    private ApiV1BwfpsOrderRequest requestMock() {
        return ApiV1BwfpsOrderRequest.builder()
                .idoc(getIDoc("Test-RefNum"))
                .build();
    }

    private IDoc getIDoc(String refNum) {
        return IDoc.builder()
                .e1edp01(E1edp01.builder()
                        .zdbmVehicleIDoc(ZdbmVehicleIDoc.builder()
                                .hersteller(refNum)
                                .build())
                        .zdbmOptionsIdoc(new ArrayList<>())
                        .zdbmPreisIDoc(ZdbmPreisIDoc.builder()
                                .dbmModPurcPrice(0d)
                                .zdbmFleetNpFzg(0d)
                                .build())
                        .build())
                .build();
    }
}
