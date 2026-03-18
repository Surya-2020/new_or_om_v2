package com.mercedesbenz.om.internal.contoller;

import static com.mercedesbenz.om.common.util.OmConstants.COMMA;
import static java.lang.Long.parseLong;

import com.mercedesbenz.om.common.dto.notification.NotificationModel;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.internal.NotificationWebSocketHandler;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api")
public class NotificationWebSocketController {

  private final BrandService brandService;
  private final NotificationWebSocketHandler notificationWebSocketHandler;

  @GetMapping("/notify")
  public String getNotification(@RequestParam(defaultValue = "3") String brands,
                                @RequestParam() String userId) {
    var values = brands.split(COMMA);
    var notifications = Arrays.stream(values)
                              .map(value -> {
                                var brand = brandService.findById(
                                    parseLong(value));
                                return new NotificationModel(
                                    brand.getName(),
                                    brand.getId(),
                                    2);
                              })
                              .toList();
    notificationWebSocketHandler.sendToUser(notifications, userId);
    return "Notifications successfully sent to Angular!";
  }
}
