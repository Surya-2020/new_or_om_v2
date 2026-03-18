package com.mercedesbenz.om.external.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.OrderAmendmentSessionRequest;
import com.mercedesbenz.om.common.dto.amend.AmendOrderRequest;
import com.mercedesbenz.om.common.dto.amend.OrderRequestId;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.orderamendment.OrderAmendmentConfigOverviewDto;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionChangeOption;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.OrderAmendmentSessionService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockData;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.OrderAmendmentSessionController;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class OrderAmendmentSessionControllerTest extends AbstractControllerTest {

    private static final String BASE_URL = "/api/order-amendment-session/v1";
    private static final long SESSION_ID = 1L;
    private static final long CONFIG_ID = 2L;
    private static final long WEIGHT_RESULT = 3L;
    private static final long AMEND_ORDER_ID = 4L;
    private static ObjectMapper objectMapper;

    @Mock
    private OrderAmendmentSessionService orderAmendmentSessionService;
    @Mock
    private AuthorityHelper authorityHelper;

    @Autowired
    private MockData mockData;

    @Override
    public Object getController() {
        return new OrderAmendmentSessionController(orderAmendmentSessionService, authorityHelper);
    }

    @BeforeAll
    static void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void testInit() throws Exception {
        OrderAmendmentSessionRequest request = new OrderAmendmentSessionRequest();
        request.setOrderId(1L);
        request.setMasterDataId(1L);
        when(orderAmendmentSessionService.init(any())).thenReturn(SESSION_ID);

        mockMvc.perform(post(BASE_URL + "/init")
                .characterEncoding(OmConstants.UTF8)
                .content(objectMapper.writeValueAsString(request))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(SESSION_ID));
    }

    @Test
    void testRetrieve() throws Exception {
        var sessionView = mockData.getSessionView();
        when(orderAmendmentSessionService.retrieve(anyLong(), anyString(), anyBoolean()))
                .thenReturn(sessionView);

        mockMvc.perform(get(BASE_URL + "/" + SESSION_ID)
                .param("language", "en")
                .param("buildability", "true")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baumuster").value(sessionView.getBaumuster()))
                .andExpect(jsonPath("$.configurationDate").value(sessionView.getConfigurationDate()));
    }

    @Test
    void testRetrieve_WithDefaults() throws Exception {
        var sessionView = mockData.getSessionView();
        when(orderAmendmentSessionService.retrieve(anyLong(), anyString(), anyBoolean()))
                .thenReturn(sessionView);

        // No query params – controller defaults apply (language=de, buildability=true)
        mockMvc.perform(get(BASE_URL + "/" + SESSION_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baumuster").value(sessionView.getBaumuster()));
    }

    @Test
    void testAlternatives() throws Exception {
        var alternatives = mockData.getSessionAlternatives();
        SessionChangeOption option = new SessionChangeOption();
        when(orderAmendmentSessionService.alternatives(anyLong(), any())).thenReturn(alternatives);

        mockMvc.perform(put(BASE_URL + "/" + SESSION_ID)
                .characterEncoding(OmConstants.UTF8)
                .content(objectMapper.writeValueAsString(option))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alternatives[0].addedComponents[0].code")
                        .value(alternatives.getAlternatives().get(0).getAddedComponents().get(0).getCode()))
                .andExpect(jsonPath("$.alternatives[0].removedComponents[0].code")
                        .value(alternatives.getAlternatives().get(0).getRemovedComponents().get(0).getCode()));
    }

    @Test
    void testUpdateConfigurationId() throws Exception {
        SessionAlternative alternative = mockData.getSessionAlternatives().getAlternatives().get(0);
        when(orderAmendmentSessionService.updateConfigurationId(anyLong(), any())).thenReturn(CONFIG_ID);

        mockMvc.perform(put(BASE_URL + "/" + SESSION_ID + "/configuration")
                .characterEncoding(OmConstants.UTF8)
                .content(objectMapper.writeValueAsString(alternative))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(CONFIG_ID));
    }

    @Test
    void testGetConfigurationOverview() throws Exception {
        OrderAmendmentConfigOverviewDto configOverviewDto = OrderAmendmentConfigOverviewDto.builder().build();
        when(orderAmendmentSessionService.getConfigOverview(anyLong())).thenReturn(configOverviewDto);

        mockMvc.perform(get(BASE_URL + "/get-config")
                .param("sessionId", String.valueOf(SESSION_ID))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateDeltaWeight() throws Exception {
        WeightDto weightDto = new WeightDto();
        weightDto.setAmount(200d);
        weightDto.setUnit("kg");
        when(orderAmendmentSessionService.updateDeltaWeight(anyLong(), any())).thenReturn(WEIGHT_RESULT);

        mockMvc.perform(put(BASE_URL + "/" + SESSION_ID + "/configuration/weight")
                .characterEncoding(OmConstants.UTF8)
                .content(objectMapper.writeValueAsString(weightDto))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(WEIGHT_RESULT));
    }

    @Test
    void testAmendOrder() throws Exception {
        AmendOrderRequest request = AmendOrderRequest.builder()
                .id(SESSION_ID)
                .externalOrderId("EXT-001")
                .build();
        when(orderAmendmentSessionService.amendOrder(any())).thenReturn(AMEND_ORDER_ID);

        mockMvc.perform(post(BASE_URL + "/amend-order")
                .characterEncoding(OmConstants.UTF8)
                .content(objectMapper.writeValueAsString(request))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(AMEND_ORDER_ID));
    }

    @Test
    void testRestoreOrder() throws Exception {
        OrderRequestId orderRequestId = OrderRequestId.builder().orderId(SESSION_ID).build();
        doNothing().when(orderAmendmentSessionService).restoreOrder(any());

        mockMvc.perform(put(BASE_URL + "/restore-order")
                .characterEncoding(OmConstants.UTF8)
                .content(objectMapper.writeValueAsString(orderRequestId))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateExternalOrderId() throws Exception {
        AmendOrderRequest request = AmendOrderRequest.builder()
                .id(SESSION_ID)
                .externalOrderId("EXT-NEW-001")
                .build();
        doNothing().when(orderAmendmentSessionService).updateExternalOrderId(any());

        mockMvc.perform(put(BASE_URL + "/update/ext-order-id")
                .characterEncoding(OmConstants.UTF8)
                .content(objectMapper.writeValueAsString(request))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());
    }
}
