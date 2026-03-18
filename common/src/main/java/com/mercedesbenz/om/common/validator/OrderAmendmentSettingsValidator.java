package com.mercedesbenz.om.common.validator;

import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.exception.InvalidInputException;

import java.time.LocalDate;
import static com.mercedesbenz.om.common.util.SalesOrderUtils.getTypeChangeFlag;

public class OrderAmendmentSettingsValidator {

    public static void validateOrderAmendmentSettings(OrderAmendmentSettings amendmentSettings) {
        if(getTypeChangeFlag(amendmentSettings) && !amendmentSettings.getOptionsCodeChange())
            throw new InvalidInputException("Option code changes must be enabled for type change");
        if(amendmentSettings.getConfigurationFreezePoint() < amendmentSettings.getTypeFreezePoint())
            throw new InvalidInputException("The configuration change freeze point always needs to be after the type change freeze point");
    }
}
