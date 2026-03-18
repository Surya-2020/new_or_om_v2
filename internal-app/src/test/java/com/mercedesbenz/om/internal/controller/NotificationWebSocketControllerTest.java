package com.mercedesbenz.om.internal.controller;

import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.notification.NotificationModel;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.internal.NotificationWebSocketHandler;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.NotificationWebSocketController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class NotificationWebSocketControllerTest extends AbstractControllerTest {

  public static final String SOCKET_API = "/api";
  private static final String USER_ID = "SYSTEM";
  private static final String BRANDS = "1,2";
  @Mock
  private BrandService brandService;
  @Mock
  private NotificationWebSocketHandler notificationWebSocketHandler;

  @Override
  public Object getController() {
    return new NotificationWebSocketController(brandService, notificationWebSocketHandler);
  }

  @Test
  void getNotificationTest() throws Exception {
    var response = "Notifications successfully sent to Angular!";
    when(brandService.findById(1))
            .thenReturn(Brand.builder().id(1L).name("Brand 1").build());
    when(brandService.findById(2))
            .thenReturn(Brand.builder().id(2L).name("Brand 2").build());
    doNothing().when(notificationWebSocketHandler).sendToUser(getNotificationModels(), USER_ID);
    mockMvc.perform(get(SOCKET_API+"/notify")
               .param("brands", String.valueOf(BRANDS))
               .param("userId", USER_ID)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").value(response));
  }

  List<NotificationModel> getNotificationModels() {
    return List.of(
            NotificationModel.builder()
                    .brandId(1L)
                    .brandName("Brand 1")
                    .count(2)
                    .build(),
            NotificationModel.builder()
                    .brandId(2L)
                    .brandName("Brand 2")
                    .count(2)
                    .build()
    );
  }
}
