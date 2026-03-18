package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.dto.base.AuditableDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.entity.json.TargetCountry;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SessionDto extends AuditableDto {
    private Long id;
    private List<TargetCountry> targetCountry;
    private Boolean active;
    private String requestDeliveryDate;
    private List<SelectableOptionCodeDto> options;
    private WeightDto deltaWeight;
    private BrandDto brand;
    private UsrDto user;
    private MasterDataDto masterData;
}
