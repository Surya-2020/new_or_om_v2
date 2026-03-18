package com.mercedesbenz.om.common.dto.bulkorder;

import com.mercedesbenz.om.common.entity.enumerated.BulkOrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.ConfigValidationStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkOrderDetailsDto {

    private Long id;
    private Long portfolioId;
    private Long masterDataId;
    private String baumuster;
    private String nst;
    private String requestedDeliveryDate;
    private String paint;
    private String codeString;
    private String countryCode;
    private String comment;
    private String externalOrderId;
    private Integer orderingVolume;
    private ConfigValidationStatus validationStatus;
    private BulkOrderStatus orderStatus;
    private String errorMsg;
    private boolean showErrorMsg;
}
