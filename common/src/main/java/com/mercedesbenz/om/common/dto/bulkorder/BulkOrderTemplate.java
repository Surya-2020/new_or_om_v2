package com.mercedesbenz.om.common.dto.bulkorder;

import com.mercedesbenz.om.common.entity.enumerated.ConfigValidationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkOrderTemplate {

    private Long portfolioId;
    private String paint;
    private List<String> codes;
    private LocalDate requestedDeliveryDate;
    private String countryCode;
    private Integer orderingVolume;
    private String comment;
    private String externalOrderId;
    private ConfigValidationStatus validationStatus;
    private Long deltaWeight;
}
