package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanStatus;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanType;
import com.mercedesbenz.om.common.entity.json.VehicleRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryPlanDto {
    private Long id;
    private DeliveryPlanStatus status;
    private int year;
    private String savedDate;
    private String submittedDate;
    private String approvalDate;
    private String changedDate;
    private DeliveryPlanType type;
    private List<VehicleRequest> vehicleRequest;
    private String comment;
    private boolean newSalesTypesAvailable;
    private boolean reviewed;
}
