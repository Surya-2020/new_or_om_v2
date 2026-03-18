package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.base.AuditableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryLocationDto extends AuditableDto {
    private Long id;
    private String tosKey;
    private String baumuster;
    private Boolean active;
    private BrandDto brand;
}
