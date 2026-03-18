package com.mercedesbenz.om.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class NstMappingDto {
    private Long id;
    private String realNst;
    private String dummyNst;
    private String baumuster;
    private BrandIdDto brand;
}
