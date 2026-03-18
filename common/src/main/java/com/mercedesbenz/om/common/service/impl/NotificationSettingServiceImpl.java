package com.mercedesbenz.om.common.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.SettingToggleDto;
import com.mercedesbenz.om.common.entity.NotificationSetting;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.repository.BrandRepository;
import com.mercedesbenz.om.common.repository.NotificationSettingRepository;
import com.mercedesbenz.om.common.repository.NotificationTypeRepository;
import com.mercedesbenz.om.common.service.NotificationSettingService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public record NotificationSettingServiceImpl(
        NotificationSettingRepository repository,
        NotificationTypeRepository notificationTypeRepository,
        BrandRepository brandRepository) implements  NotificationSettingService{

  @Override
  public List<Long> getCurrentSettings(Long brandId, String user, String module) {
    return repository.findByBrand_IdAndUserIdAndModule(
            brandId, user, module
    ).stream().map(setting -> setting.getNotificationType().getId()).toList();
  }

  @Override
  public String toggleSettings(List<SettingToggleDto> settings, Long brandId, String user, String module) {
    settings.forEach(
            setting -> toggleSetting(setting, brandId, user, module)
    );
    return "Saved Successfully";
  }

  private void toggleSetting(SettingToggleDto setting, Long brandId, String user, String module) {
    var optionalNotificationSetting = repository.findByNotificationType_IdAndBrand_IdAndUserIdAndModule(
            setting.getId(), brandId, user, module
    );
    boolean enabled = setting.getEnable();
    if(optionalNotificationSetting.isPresent()) {
      if(!enabled) {
        /* if entry exists delete entry if disabled now */
        var notificationSetting = optionalNotificationSetting.get();
        repository.delete(notificationSetting);
      }
    } else {
      var optionalNotificationType = notificationTypeRepository.findById(setting.getId());
      if(optionalNotificationType.isPresent() && enabled) {
        /* if entry not exists then create new entry if enabled now */
        var notificationType = optionalNotificationType.get();
        var brand = brandRepository.findById(brandId);
        if(brand.isPresent()) {
          var notificationSetting = NotificationSetting.builder()
                  .brand(brand.get())
                  .userId(user)
                  .notificationType(notificationType)
                  .module(module)
                  .build();
          repository.save(notificationSetting);
        }
      }
    }
  }

	@Override
	public void updateOrderAmendmentNotificationSetting(OrderAmendmentSettings newOrderAmendmentSettings) {
		log.info("Notification setting reset started ");
		boolean isfieldsDisabled = newOrderAmendmentSettings.getColorCodeChange()
				|| newOrderAmendmentSettings.getDeltaWeightChange()
				|| newOrderAmendmentSettings.getOptionsCodeChange()
				|| newOrderAmendmentSettings.getExternalOrderIdChange() || newOrderAmendmentSettings.getNstChange()
				|| newOrderAmendmentSettings.getSteeringChange() || newOrderAmendmentSettings.getWheelbaseChange();
		log.info("Order Amendment setting disabled for all the options :: {}" ,String.valueOf(isfieldsDisabled));
		if (!isfieldsDisabled) {
			repository.deleteNotificationByTypeAndBrandId(List.of(20L, 21L, 22L),
					newOrderAmendmentSettings.getBrand().getId());

		} else {

			boolean configChangeDisabled = newOrderAmendmentSettings.getColorCodeChange()
					|| newOrderAmendmentSettings.getDeltaWeightChange()
					|| newOrderAmendmentSettings.getOptionsCodeChange();
			log.info("Order Amendment setting disabled for all Config change options :: {}" ,String.valueOf(configChangeDisabled));
			if (!configChangeDisabled) {
				repository.deleteNotificationByTypeAndBrandId(List.of(22L),
						newOrderAmendmentSettings.getBrand().getId());

			}			
			boolean typeChangeDisabled = newOrderAmendmentSettings.getNstChange()
					|| newOrderAmendmentSettings.getSteeringChange()
					|| newOrderAmendmentSettings.getWheelbaseChange();
			log.info("Order Amendment setting disabled for all Type change options :: {}" ,String.valueOf(typeChangeDisabled));
			if (!typeChangeDisabled) {
				repository.deleteNotificationByTypeAndBrandId(List.of(21L),
						newOrderAmendmentSettings.getBrand().getId());

			}
		}
		log.info("Notification setting reset ended ");
	}
}
