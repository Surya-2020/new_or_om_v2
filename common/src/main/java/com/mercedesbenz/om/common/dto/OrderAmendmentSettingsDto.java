package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.dto.ordertransmission.OrderInfoMetadata;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderTransmission;
import com.mercedesbenz.om.common.entity.Brand;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class OrderAmendmentSettingsDto {
    private Boolean deltaWeightChange;
    private Boolean colorCodeChange;
    private Boolean optionsCodeChange;
    private Integer configurationFreezePoint;
    private Boolean externalOrderIdChange;
    private Integer customerInfoFreezePoint;
    private Boolean nstChange;
    private Boolean steeringChange;
    private Boolean wheelbaseChange;
    private Boolean grossVehicleWeightChange;
    private Integer typeFreezePoint;
}
