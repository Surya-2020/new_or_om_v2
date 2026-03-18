package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.repository.*;
import com.mercedesbenz.om.common.service.impl.UserNotificationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserNotificationServiceTest {

    private static final Long ID1 = 3L;
    private static final Long ID2 = 1L;
    private static final Long BRAND_ID = 3L;
    private static final Long TYPE_ID = 6L;
    private static final String REF_NUM = "15";
    private static final String SOURCE = "Nightly Job";
    private static final String USER = "SYSTEM";
    private static final String MODULE = "INT/EXT";
    private static final String CUSTOMIZED = "MDD - Factory Data Updates via Retrieve Options available";
    private static final List<Long> SETTINGS = List.of(ID1, ID2);
    private static final List<Long> NOTIFICATION_IDS = List.of(ID1, ID2);
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private UserNotificationRepository userNotificationRepository;
    @Mock
    private NotificationSettingService notificationSettingService;
    @Mock
    private NotificationTypeRepository notificationTypeRepository;
    @Mock
    private UserNotificationViewRepository userNotificationViewRepository;
    @Mock
    private BrandRepository brandRepository;
    @InjectMocks
    private UserNotificationServiceImpl service;

    @Test
    void getLatestNotificationsTest() {
        var userNotification = getUserNotification(ID2);
        userNotification.setCount(1);
        userNotification.setLastModifiedDate(ZonedDateTime.now().plusMinutes(100));
        var userNotifications = List.of(getUserNotification(ID1), getUserNotification(ID2), userNotification);
        when(notificationSettingService.getCurrentSettings(BRAND_ID, USER, MODULE))
                .thenReturn(SETTINGS);
        when(userNotificationRepository.findByUserIdAndBrandIdAndModuleAndNotificationTypeIdInAndIsReadFalse(
                USER, BRAND_ID, MODULE, SETTINGS
        )).thenReturn(userNotifications);

        var response = service.getLatestNotifications(BRAND_ID, USER, MODULE);
        assertEquals(2, response.size());
        assertEquals(ID2, response.get(0).getId());
        assertEquals(ID1, response.get(1).getId());
        assertEquals(CUSTOMIZED, response.get(1).getContent());
    }

    @Test
    void triggerTest_WhenSplitScenario() {
        var notificationType = getNotificationType(TYPE_ID);
        notificationType.setNotificationCategory(3); // split scenario
        var brand = getBrand();
        var userNotification = getUserNotification(ID1);
        var userNotificationViews = getUserNotificationViews();
        var captor = ArgumentCaptor.forClass(UserNotification.class);
        when(userNotificationViewRepository.findAllByUserId(USER))
                .thenReturn(userNotificationViews);
        when(notificationTypeRepository.findById(TYPE_ID))
                .thenReturn(Optional.of(notificationType));
        when(brandRepository.findById(BRAND_ID))
                .thenReturn(Optional.of(brand));
        when(userNotificationRepository.save(captor.capture()))
                .thenReturn(userNotification);

        service.trigger(USER);
        verify(userNotificationRepository, times(0))
                .findByUserIdAndBrandIdAndNotificationTypeIdAndModule(USER, BRAND_ID, TYPE_ID, MODULE);
    }

    @Test
    void triggerTest_ViewEntryFound() {
        var notificationType = getNotificationType(TYPE_ID);
        var brand = getBrand();
        var userNotification = getUserNotification(ID1);
        var userNotificationViews = getUserNotificationViews();
        var captor = ArgumentCaptor.forClass(UserNotification.class);
        when(userNotificationViewRepository.findAllByUserId(USER))
                .thenReturn(userNotificationViews);
        when(notificationTypeRepository.findById(TYPE_ID))
                .thenReturn(Optional.of(notificationType));
        when(brandRepository.findById(BRAND_ID))
                .thenReturn(Optional.of(brand));
        when(userNotificationRepository.findByUserIdAndBrandIdAndNotificationTypeIdAndModule(
                USER, BRAND_ID, TYPE_ID, MODULE
        )).thenReturn(Optional.of(userNotification));
        when(userNotificationRepository.save(captor.capture()))
                .thenReturn(userNotification);

        service.trigger(USER);
        verify(userNotificationRepository, times(1))
                .findByUserIdAndBrandIdAndNotificationTypeIdAndModule(USER, BRAND_ID, TYPE_ID, MODULE);
        assertEquals(false, captor.getValue().getIsRead());
        assertEquals(15, captor.getValue().getCount());
        assertEquals(MODULE, captor.getValue().getModule());
    }

    @Test
    void triggerTest_ViewEntryNotFound() {
        var notificationType = getNotificationType(TYPE_ID);
        var brand = getBrand();
        var userNotification = getUserNotification(ID1);
        var userNotificationViews = getUserNotificationViews();
        var captor = ArgumentCaptor.forClass(UserNotification.class);
        when(userNotificationViewRepository.findAllByUserId(USER))
                .thenReturn(userNotificationViews);
        when(notificationTypeRepository.findById(TYPE_ID))
                .thenReturn(Optional.of(notificationType));
        when(brandRepository.findById(BRAND_ID))
                .thenReturn(Optional.of(brand));
        when(userNotificationRepository.findByUserIdAndBrandIdAndNotificationTypeIdAndModule(
                USER, BRAND_ID, TYPE_ID, MODULE
        )).thenReturn(Optional.empty());
        when(userNotificationRepository.save(captor.capture()))
                .thenReturn(userNotification);

        service.trigger(USER);
        verify(userNotificationRepository, times(1))
                .findByUserIdAndBrandIdAndNotificationTypeIdAndModule(USER, BRAND_ID, TYPE_ID, MODULE);
    }

    @Test
    void sessionUpdateTest() {
        var userNotifications = List.of(
                getUserNotification(ID1),
                getUserNotification(ID2),
                getUserNotification(ID1)
        );
        when(userNotificationRepository.findAllByUserIdAndModuleAndIsReadFalse(
                USER, MODULE
        )).thenReturn(userNotifications);

        when(notificationSettingService.getCurrentSettings(BRAND_ID, USER, MODULE))
                .thenReturn(SETTINGS);

        var response = service.sessionUpdate(USER, MODULE);
        assertEquals(BRAND_ID, response.keySet().stream().toList().get(0));
        assertEquals(2, response.get(BRAND_ID).getCount());
    }

    @Test
    void saveNotificationTest_WhenSplitScenario() {
        var notificationType = getNotificationType(TYPE_ID);
        var brand = getBrand();
        var notification = getNotification();
        var captor = ArgumentCaptor.forClass(Notification.class);
        when(notificationTypeRepository.findById(TYPE_ID))
                .thenReturn(Optional.of(notificationType));
        when(brandRepository.findById(BRAND_ID))
                .thenReturn(Optional.of(brand));
        when(notificationRepository.save(captor.capture()))
                .thenReturn(notification);
        service.saveNotification(TYPE_ID, BRAND_ID, SOURCE, "1", 3);

        verify(notificationRepository, times(0))
                .findByBrandIdAndNotificationTypeId(BRAND_ID, TYPE_ID);
    }

    @Test
    void saveNotificationTest_WhenCountInitially() {
        var notificationType = getNotificationType(TYPE_ID);
        var brand = getBrand();
        var notification = getNotification();
        var captor = ArgumentCaptor.forClass(Notification.class);
        when(notificationTypeRepository.findById(TYPE_ID))
                .thenReturn(Optional.of(notificationType));
        when(brandRepository.findById(BRAND_ID))
                .thenReturn(Optional.of(brand));
        when(notificationRepository.findByBrandIdAndNotificationTypeId(BRAND_ID, TYPE_ID))
                .thenReturn(Optional.empty());
        when(notificationRepository.save(captor.capture()))
                .thenReturn(notification);
        service.saveNotification(TYPE_ID, BRAND_ID, SOURCE, REF_NUM, 2);

        verify(notificationRepository, times(1))
                .findByBrandIdAndNotificationTypeId(BRAND_ID, TYPE_ID);
    }

    @Test
    void saveNotificationTest_WhenCountChanges() {
        var notificationType = getNotificationType(TYPE_ID);
        var brand = getBrand();
        var notification = getNotification();
        var captor = ArgumentCaptor.forClass(Notification.class);
        when(notificationTypeRepository.findById(TYPE_ID))
                .thenReturn(Optional.of(notificationType));
        when(brandRepository.findById(BRAND_ID))
                .thenReturn(Optional.of(brand));
        when(notificationRepository.findByBrandIdAndNotificationTypeId(BRAND_ID, TYPE_ID))
                .thenReturn(Optional.of(notification));
        when(notificationRepository.save(captor.capture()))
                .thenReturn(notification);
        service.saveNotification(TYPE_ID, BRAND_ID, SOURCE, "20", 2);

        verify(notificationRepository, times(1))
                .findByBrandIdAndNotificationTypeId(BRAND_ID, TYPE_ID);
        assertEquals("20", captor.getValue().getReferenceNumber());
    }

    @Test
    void saveNotificationTest_WhenCountNotChanges() {
        var notificationType = getNotificationType(TYPE_ID);
        var brand = getBrand();
        var notification = getNotification();
        when(notificationTypeRepository.findById(TYPE_ID))
                .thenReturn(Optional.of(notificationType));
        when(brandRepository.findById(BRAND_ID))
                .thenReturn(Optional.of(brand));
        when(notificationRepository.findByBrandIdAndNotificationTypeId(BRAND_ID, TYPE_ID))
                .thenReturn(Optional.of(notification));
        service.saveNotification(TYPE_ID, BRAND_ID, SOURCE, REF_NUM, 2);

        verify(notificationRepository, times(1))
                .findByBrandIdAndNotificationTypeId(BRAND_ID, TYPE_ID);
        verify(notificationRepository, times(0))
                .save(any());
    }

    @Test
    void markAsReadTest() {
        var userNotifications = getUserNotifications();
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<UserNotification>> captor = ArgumentCaptor.forClass(List.class);
        when(userNotificationRepository.findAllByUserIdAndIdInAndIsReadFalse(
                USER, NOTIFICATION_IDS
        )).thenReturn(userNotifications);
        when(userNotificationRepository.saveAll(captor.capture()))
                .thenReturn(userNotifications);

        var response = service.markAsRead(USER, NOTIFICATION_IDS);
        assertEquals("Marked as read successfully", response);
        assertEquals(userNotifications.size(), captor.getValue().size());
        assertEquals(true, captor.getValue().get(0).getIsRead());
    }

    @Test
    void markAllAsReadTest() {
        var userNotifications = getUserNotifications();
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<UserNotification>> captor = ArgumentCaptor.forClass(List.class);
        when(userNotificationRepository.findAllByUserIdAndBrandIdAndModuleAndIsReadFalse(
                USER, BRAND_ID, MODULE
        )).thenReturn(userNotifications);
        when(userNotificationRepository.saveAll(captor.capture()))
                .thenReturn(userNotifications);

        var response = service.markAllAsRead(USER, BRAND_ID, MODULE);
        assertEquals("Marked all as read successfully", response);
        assertEquals(userNotifications.size(), captor.getValue().size());
        assertEquals(true, captor.getValue().get(0).getIsRead());
    }

    List<UserNotificationView> getUserNotificationViews() {
        return List.of(
                UserNotificationView.builder()
                        .notificationTypeId(TYPE_ID)
                        .brandId(BRAND_ID)
                        .isRead(true)
                        .userId(USER)
                        .module(MODULE)
                        .count(15)
                        .build()
        );
    }

    List<UserNotification> getUserNotifications() {
        return List.of(
                getUserNotification(ID1),
                getUserNotification(ID2)
        );
    }

    UserNotification getUserNotification(Long id) {
        var userNotification = UserNotification.builder()
                .id(id)
                .notificationType(getNotificationType(id))
                .brand(getBrand())
                .module(MODULE)
                .userId(USER)
                .count(0)
                .build();
        userNotification.setLastModifiedDate(ZonedDateTime.now());
        return userNotification;
    }

    NotificationType getNotificationType(Long id) {
        var notificationCategory = (Objects.equals(id, ID1)) ? 1 : 2;
        return NotificationType.builder()
                .id(id)
                .notificationCategory(notificationCategory)
                .build();
    }

    Brand getBrand() {
        return Brand.builder()
                .id(BRAND_ID)
                .build();
    }

    Notification getNotification() {
        var notificationType = getNotificationType(TYPE_ID);
        return Notification.builder()
                .notificationType(notificationType)
                .notificationCategory(notificationType.getNotificationCategory())
                .brand(getBrand())
                .source(SOURCE)
                .referenceNumber(REF_NUM)
                .build();
    }
}
