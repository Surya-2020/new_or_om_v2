package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.dto.abh.AbhInquiry;
import com.mercedesbenz.om.common.enumeration.AbhType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class AbhScopeDto {
    private Long id;
    private Long orderId;
    private String gcApprovalNumber;
    private AbhInquiry inquiry;
    private String abhPartnerName;
    private String bodyBuilderId;
    private AbhType abhType;
}
