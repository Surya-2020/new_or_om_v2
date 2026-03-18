package com.mercedesbenz.om.common.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.SettingToggleDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.NotificationSetting;
import com.mercedesbenz.om.common.entity.NotificationType;
import com.mercedesbenz.om.common.repository.BrandRepository;
import com.mercedesbenz.om.common.repository.NotificationSettingRepository;
import com.mercedesbenz.om.common.repository.NotificationTypeRepository;
import com.mercedesbenz.om.common.service.impl.NotificationSettingServiceImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationSettingServiceTest {

    private static final Long ID1 = 1L;
    private static final Long ID2 = 2L;
    private static final Long BRAND_ID = 3L;
    private static final String USER = "SYSTEM";
    private static final String MODULE = "INT/EXT";
    private static final String TYPE_NAME_1 = "Type Not Successful";
    private static final String TYPE_NAME_2 = "Type Not Executed";
    @Mock
    private NotificationSettingRepository notificationSettingRepository;
    @Mock
    private NotificationTypeRepository notificationTypeRepository;
    @Mock
    private BrandRepository brandRepository;
    @InjectMocks
    private NotificationSettingServiceImpl service;

    @Test
    void getCurrentSettingsTest() {
        when(notificationSettingRepository.findByBrand_IdAndUserIdAndModule(BRAND_ID, USER, MODULE))
                .thenReturn(getNotificationSettings());

        var response = service.getCurrentSettings(BRAND_ID, USER, MODULE);
        assertEquals(2, response.size());
        assertEquals(ID1, response.get(0));
        assertEquals(ID2, response.get(1));
    }

    @Test
    void toggleSettingsTest() {
        var expected = "Saved Successfully";
        var existingEntry = getNotificationSetting(ID1);
        when(notificationSettingRepository.findByNotificationType_IdAndBrand_IdAndUserIdAndModule(ID1, BRAND_ID, USER, MODULE))
                .thenReturn(Optional.of(existingEntry));
        var newEntry = getNotificationSetting(ID2);
        when(notificationTypeRepository.findById(ID2))
                .thenReturn(Optional.of(newEntry.getNotificationType()));
        when(brandRepository.findById(BRAND_ID))
                .thenReturn(Optional.of(getBrand()));
        var settingToggleList = getSettingToggleList();
        var response = service.toggleSettings(settingToggleList, BRAND_ID, USER, MODULE);
        assertEquals(expected, response);
        verify(notificationSettingRepository, times(1)).delete(existingEntry);
        verify(notificationSettingRepository, times(1)).save(newEntry);

    }

    List<NotificationSetting> getNotificationSettings() {
        return List.of(
                getNotificationSetting(ID1),
                getNotificationSetting(ID2)
        );
    }

    NotificationSetting getNotificationSetting(Long id) {
        return NotificationSetting.builder()
                .notificationType(getNotificationType(id))
                .brand(getBrand())
                .module(MODULE)
                .userId(USER)
                .build();
    }

    Brand getBrand() {
        return Brand.builder()
                .id(BRAND_ID)
                .build();
    }

    NotificationType getNotificationType(Long id) {
        return NotificationType.builder()
                .id(id)
                .name(id == 1 ? TYPE_NAME_1 : TYPE_NAME_2)
                .build();
    }

    List<SettingToggleDto> getSettingToggleList() {
        return List.of(
                SettingToggleDto.builder()
                        .id(ID1)
                        .enable(false)
                        .build(),
                SettingToggleDto.builder()
                        .id(ID2)
                        .enable(true)
                        .build()
        );
    }
}
