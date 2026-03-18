package com.mercedesbenz.om.common.dto;


import com.mercedesbenz.om.common.dto.base.AuditableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ParentMasterDataDto extends AuditableDto {
    private Long id;
    private Boolean active;
    private Boolean hidden;
}
