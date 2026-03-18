package com.mercedesbenz.om.external.controller;

import static com.mercedesbenz.om.common.util.OmConstants.UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.SettingToggleDto;
import com.mercedesbenz.om.common.service.NotificationSettingService;
import com.mercedesbenz.om.external.NotificationWebSocketHandler;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.NotificationSettingController;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class NotificationSettingControllerTest extends AbstractControllerTest {

    public static final String API_NOTIFICATION_SETTING_V_1 = "/api/notification-setting/v1";
    private static final String USER = "SYSTEM";
    private static final Long BRAND_ID = 3L;
    private static final String MODULE = "EXT";
    private static final Long SETTING_ID = 1L;
    private static final Boolean SETTING_ENABLE = true;
    @Autowired
    private final Gson gson = new Gson();
    @Mock
    private NotificationSettingService notificationSettingService;
    @Mock
    private NotificationWebSocketHandler notificationWebSocketHandler;
    @Override
    public Object getController() {
        return new NotificationSettingController(notificationSettingService, notificationWebSocketHandler);
    }

    @Test
    void getCurrentSettingsTest() throws Exception {
        var response = List.of(1L,2L,3L);
        when(notificationSettingService.getCurrentSettings(BRAND_ID, USER, MODULE))
                .thenReturn(response);
        mockMvc.perform(get(API_NOTIFICATION_SETTING_V_1)
                        .param("brandId", String.valueOf(BRAND_ID))
                        .param("user", USER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(response.size()))
                .andExpect(jsonPath("$.[0]").value(1L))
                .andExpect(jsonPath("$.[1]").value(2L))
                .andExpect(jsonPath("$.[2]").value(3L));
    }

    @Test
    void updateTest() throws Exception {
        var response = "Saved Successfully";
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<SettingToggleDto>> captor = ArgumentCaptor.forClass(List.class);
        when(notificationSettingService.toggleSettings(captor.capture(), anyLong(), anyString(), anyString()))
                .thenReturn(response);
        doNothing().when(notificationWebSocketHandler).fetchNotification(USER);

        mockMvc.perform(put(API_NOTIFICATION_SETTING_V_1)
                        .param("brandId",String.valueOf(BRAND_ID))
                        .param("user", USER)
                        .content(gsonMock())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .characterEncoding(UTF8))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(response));

        assertEquals(SETTING_ID, captor.getValue().get(0).getId());
        assertEquals(SETTING_ENABLE, captor.getValue().get(0).getEnable());

        verify(notificationWebSocketHandler, times(1)).fetchNotification(USER);
    }

    List<SettingToggleDto> mock() {
        return List.of(
                SettingToggleDto.builder()
                        .id(SETTING_ID)
                        .enable(SETTING_ENABLE)
                        .build()
        );
    }

    String gsonMock() {
        return gson.toJson(mock());
    }
}
