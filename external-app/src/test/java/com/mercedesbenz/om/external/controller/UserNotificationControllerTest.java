package com.mercedesbenz.om.external.controller;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.NotificationDto;
import com.mercedesbenz.om.common.service.UserNotificationService;
import com.mercedesbenz.om.external.NotificationWebSocketHandler;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.UserNotificationController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class UserNotificationControllerTest extends AbstractControllerTest {

  public static final String API_NOTIFICATION_V1 = "/api/notification/v1";
  private static final long BRAND_ID = 2;
  private static final String USER_ID = "SYSTEM";
  private static final String CONTENT = "MDD - There are currently 100 Portfolio Models in Test Status red (Test not successful)";
  @Mock
  private UserNotificationService userNotificationService;
  @Mock
  private NotificationWebSocketHandler notificationWebSocketHandler;
  @Autowired
  private final Gson gson = new Gson();

  @Override
  public Object getController() {
    return new UserNotificationController(userNotificationService, notificationWebSocketHandler);
  }

  @Test
  void getLatestNotificationsTest() throws Exception {
    var notificationList = getNotificationDtoList();
    when(userNotificationService.getLatestNotifications(BRAND_ID, USER_ID, "EXT"))
            .thenReturn(notificationList);
    mockMvc.perform(get(API_NOTIFICATION_V1)
               .param("brandId", String.valueOf(BRAND_ID))
               .param("userId", USER_ID)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(notificationList.size()))
           .andExpect(jsonPath("$.[0].content").value(CONTENT));
  }

  @Test
  void markAsReadTest() throws Exception {
    var ids = List.of(1L,2L);
    var response = "Marked as read successfully";
    when(userNotificationService.markAsRead(USER_ID, ids))
            .thenReturn(response);
    doNothing().when(notificationWebSocketHandler)
                    .fetchNotification(USER_ID);
    mockMvc.perform(put(API_NOTIFICATION_V1)
                    .param("userId", USER_ID)
                    .content(gson.toJson(ids))
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value(response));
    verify(notificationWebSocketHandler, times(1))
            .fetchNotification(USER_ID);
  }

  @Test
  void markAllAsReadTest() throws Exception {
    var response = "Marked all as read successfully";
    when(userNotificationService.markAllAsRead(USER_ID, BRAND_ID, "EXT"))
            .thenReturn(response);
    doNothing().when(notificationWebSocketHandler)
            .fetchNotification(USER_ID);
    mockMvc.perform(put(API_NOTIFICATION_V1 + "/all")
                    .param("userId", USER_ID)
                    .param("brandId", String.valueOf(BRAND_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value(response));
    verify(notificationWebSocketHandler, times(1))
            .fetchNotification(USER_ID);
  }

  List<NotificationDto> getNotificationDtoList() {
    return List.of(getNotificationDto());
  }

  NotificationDto getNotificationDto() {
    return NotificationDto.builder()
            .id(1L)
            .isRead(false)
            .content(CONTENT)
            .createdDate(LocalDateTime.now().toString())
            .build();
  }
}
