package com.mercedesbenz.om.external.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mercedesbenz.om.common.dto.SystemStatusDto;
import com.mercedesbenz.om.common.service.SystemStatusService;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.SystemStatusController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class SystemStatusControllerTest extends AbstractControllerTest {

    private static final String API_SYSTEM_STATUS_V1 = "/api/system-status/v1";

    @Mock
    private SystemStatusService systemStatusService;

    @Override
    public Object getController() {
        return new SystemStatusController(systemStatusService);
    }

    @Test
    void getCurrentSystemStatus_returnsCurrentStatus() throws Exception {
        var mock = SystemStatusDto.builder()
                .systemDown(false)
                .downtimeMessage("")
                .systemDownNotice(false)
                .downtimePriorMessage("")
                .build();

        when(systemStatusService.getCurrentSystemStatus()).thenReturn(mock);

        mockMvc.perform(get(API_SYSTEM_STATUS_V1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.systemDown").value(mock.isSystemDown()))
                .andExpect(jsonPath("$.downtimeMessage").value(mock.getDowntimeMessage()))
                .andExpect(jsonPath("$.systemDownNotice").value(mock.isSystemDownNotice()))
                .andExpect(jsonPath("$.downtimePriorMessage").value(mock.getDowntimePriorMessage()));
    }
}

