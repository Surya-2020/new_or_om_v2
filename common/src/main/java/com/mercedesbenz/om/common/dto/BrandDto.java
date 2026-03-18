package com.mercedesbenz.om.common.dto;

import java.util.List;
import java.util.Set;

import com.mercedesbenz.om.common.dto.base.AuditableDto;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class BrandDto extends AuditableDto {

  private Long id;
  private String name;
  private String customerNumber;
  private String organizationCode;
  private String targetMarket;
  private Boolean prebooking;
  private Boolean enhancedPrebooking;
  private List<String> nstPrefixes;
  private String legalName;
  private Integer orderLeadTime;
  private Boolean active;
  private Set<String> roles;
  private Boolean fixedPrice;
  private Organization organization;
  private List<String> views;
}
