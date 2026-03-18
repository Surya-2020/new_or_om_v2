package com.mercedesbenz.om.pub.controller;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.request.ApiV1AlternativesRequest;
import com.mercedesbenz.om.common.dto.response.ApiV1AlternativesResponseElem;
import com.mercedesbenz.om.common.service.AlternativesService;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.pub.common.AbstractControllerTest;
import com.mercedesbenz.om.pub.config.MockedDataSource;
import com.mercedesbenz.om.pub.contoller.ApiV1AlternativesController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;

import java.util.List;

import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class ApiV1AlternativesControllerTest extends AbstractControllerTest {

    public static final String API_V_1_ALTERNATIVES = "/api/v1/alternatives";

    private static final long PORTFOLIO_ID = 1111_1111L;
    private static final String VEHICLE_ID = "Test-Vehicle_Id";
    private static final String AUTHORITY = "EURA MOBIL";

    @Mock
    private AlternativesService alternativesService;
    @Mock
    private SystemStatusService systemStatusService;
    @Autowired
    private final Gson gson = new Gson();

    @Override
    public Object getController() {
        return new ApiV1AlternativesController(alternativesService, systemStatusService);
    }

    @Test
    @WithMockUser(authorities = {AUTHORITY})
    void alternativesTest() throws Exception {
        var mock = List.of(responseMock());
        var requestMock = requestMock();
        when(alternativesService.alternatives(AUTHORITY, requestMock))
                .thenReturn(mock);
        mockMvc.perform(get(API_V_1_ALTERNATIVES)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gson.toJson(requestMock))
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vehicleId").value(VEHICLE_ID));
    }

    private ApiV1AlternativesResponseElem responseMock() {
        return ApiV1AlternativesResponseElem.builder()
                .vehicleId(VEHICLE_ID)
                .build();
    }

    private ApiV1AlternativesRequest requestMock() {
        return ApiV1AlternativesRequest.builder()
                .portfolioId(PORTFOLIO_ID)
                .build();
    }
}
