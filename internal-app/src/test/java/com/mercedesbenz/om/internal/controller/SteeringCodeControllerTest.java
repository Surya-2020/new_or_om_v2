package com.mercedesbenz.om.internal.controller;

import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.entity.SteeringCode;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.SteeringCodeController;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class SteeringCodeControllerTest extends AbstractControllerTest {

    public static final String API_STEERING_V_1 = "/api/steering/v1";
    private static final long ID = 1111_1111L;
    private static final String CODE = "AB1";
    @Autowired
    private final Gson gson = new Gson();
    @Mock
    private SteeringCodeService steeringCodeService;
    @Mock
    private AuthorityHelper authorityHelper;

    @Override
    public Object getController() {
        return new SteeringCodeController(steeringCodeService, authorityHelper);
    }

    @Test
    void getSteeringCodesTest() throws Exception {
        var response = List.of(steeringCodeMock());
        when(steeringCodeService.getSteeringCodes()).thenReturn(response);
        mockMvc.perform(get(API_STEERING_V_1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(response.size()))
                .andExpect(jsonPath("$.[0].id").value(ID))
                .andExpect(jsonPath("$.[0].code").value(CODE));
    }

    @Test
    void createSteeringCodesTest() throws Exception {
        var response = List.of(steeringCodeMock());
        when(steeringCodeService.createSteeringCodes(CODE)).thenReturn(response);
        mockMvc.perform(post(API_STEERING_V_1)
                        .param("steeringCodes", CODE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(response.size()))
                .andExpect(jsonPath("$.[0].id").value(ID))
                .andExpect(jsonPath("$.[0].code").value(CODE));
    }

    @Test
    void deleteSteeringCodeTest() throws Exception {
        doNothing().when(steeringCodeService).deleteSteeringCode(steeringCodeMock());
        mockMvc.perform(delete(API_STEERING_V_1)
                        .content(gsonMock())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .characterEncoding(UTF8));
        verify(steeringCodeService, times(1)).deleteSteeringCode(steeringCodeMock());
    }

    SteeringCode steeringCodeMock() {
        return SteeringCode.builder()
                .id(ID)
                .code(CODE)
                .build();
    }

    String gsonMock() {
        return gson.toJson(steeringCodeMock());
    }
}
