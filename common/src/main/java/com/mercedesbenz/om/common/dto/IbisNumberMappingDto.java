package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.base.AuditableDto;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IbisNumberMappingDto {
    private Long id;

    @NotNull
    private String portfolioModelName;

    @NotNull
    private String ibisNumber;

    @NotNull
    private String validFrom;

    @NotNull
    private String validTo;

    @NotNull
    private Integer maximumVehicleLimit;

    @NotNull
    private Boolean active;

    private Integer vehiclesLeft;

    private BrandIdDto brand;
}
