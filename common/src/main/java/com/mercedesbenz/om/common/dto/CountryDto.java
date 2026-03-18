package com.mercedesbenz.om.common.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercedesbenz.om.common.dto.base.AuditableDto;
import jakarta.persistence.Column;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CountryDto extends AuditableDto {
    private Long id;
    private String countryCode;
    private String isoCountryCode;
    private String countryName;
    private String enCountryName;
    private Boolean active;
}
