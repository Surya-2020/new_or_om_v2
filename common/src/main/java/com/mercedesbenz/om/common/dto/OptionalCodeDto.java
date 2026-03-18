package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.dto.base.AuditableDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class OptionalCodeDto {
    private Long id;

    private String mbOptionalCode;
    private String bwfpsCode;
    private String bwfpsCodeDescription;
    private Boolean active;
    private BrandIdDto brand;
    private CodesDto omittedCodes;
    private String baumuster;
    private CodesDto relatedCodes;
}
