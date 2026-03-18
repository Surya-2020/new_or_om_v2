package com.mercedesbenz.om.common.dto;

import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationLevelBrandDto {

  private OrganizationLevel organizationLevel;
  private Map<String, String> tokenDetails;
  private String policyUrl;
  private CountryDto countryDto;
  private List<BrandDto> brand;
  private String user;
}
