package com.mercedesbenz.om.common.view.provider.impl;

import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.repository.OrderAmendmentSettingsRepository;
import com.mercedesbenz.om.common.util.SalesOrderUtils;
import com.mercedesbenz.om.common.view.enumeration.OrderAmendmentViewEnum;
import com.mercedesbenz.om.common.view.provider.ViewProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Service
public class OrderAmendmentView implements ViewProvider {

    @Autowired
    OrderAmendmentSettingsRepository orderAmendmentSettingsRepository;

    @Override
    public List<String> provide(Long brandId) {
        OrderAmendmentSettings orderAmendmentSettings = orderAmendmentSettingsRepository.findByBrand_Id(brandId);

        List<Supplier<Optional<String>>> conditions = List.of(
                () -> getConfigChangeView(orderAmendmentSettings),
                () -> getTypeChangeView(orderAmendmentSettings),
                () -> getCustomerInfoChangeView(orderAmendmentSettings),
                () -> getAmendmentEnabledView(orderAmendmentSettings)
        );

        return conditions.stream()
                .map(Supplier::get)
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<String> getConfigChangeView(OrderAmendmentSettings orderAmendmentSettings) {
        if(SalesOrderUtils.getConfigChangeFlag(orderAmendmentSettings))
            return Optional.of(OrderAmendmentViewEnum.CONFIG_CHANGE_AMENDMENT.getValue());
        return Optional.empty();
    }

    private Optional<String> getTypeChangeView(OrderAmendmentSettings orderAmendmentSettings) {
        if(SalesOrderUtils.getTypeChangeFlag(orderAmendmentSettings))
            return Optional.of(OrderAmendmentViewEnum.TYPE_CHANGE_AMENDMENT.getValue());
        return Optional.empty();
    }

    private Optional<String> getCustomerInfoChangeView(OrderAmendmentSettings orderAmendmentSettings) {
        if(SalesOrderUtils.getCustomerInfoFlag(orderAmendmentSettings))
            return Optional.of(OrderAmendmentViewEnum.CUSTOMER_INFO_AMENDMENT.getValue());
        return Optional.empty();
    }

    private Optional<String> getAmendmentEnabledView(OrderAmendmentSettings orderAmendmentSettings) {
        if(SalesOrderUtils.isAmendmentEnabled(orderAmendmentSettings))
            return Optional.of(OrderAmendmentViewEnum.ORDER_AMENDMENT.getValue());
        return Optional.empty();
    }

}
